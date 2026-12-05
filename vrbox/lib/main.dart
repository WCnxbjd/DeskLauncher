import 'dart:async';
import 'dart:math';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:sensors_plus/sensors_plus.dart';
import 'package:wakelock_plus/wakelock_plus.dart';

import 'apps.dart';
import 'gaze.dart';
import 'head_tracker.dart';
import 'mr_camera.dart';
import 'vr_view.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await SystemChrome.setPreferredOrientations(
      [DeviceOrientation.landscapeLeft, DeviceOrientation.landscapeRight]);
  await SystemChrome.setEnabledSystemUIMode(SystemUiMode.immersiveSticky);
  runApp(const MaterialApp(debugShowCheckedModeBanner: false, home: VrHome()));
}

class VrHome extends StatefulWidget {
  const VrHome({super.key});

  @override
  State<VrHome> createState() => _VrHomeState();
}

class _VrHomeState extends State<VrHome> with WidgetsBindingObserver {
  final _tracker = HeadTracker();
  final _gaze = Gaze();
  final _clock = Stopwatch()..start();
  final _subs = <StreamSubscription<Object>>[];
  late final _mr = MrCamera(
    onPinch: _onPinch,
    onError: (m) {
      if (mounted) setState(() => _message = m);
    },
  );
  Size _eyeSize = Size.zero;
  List<AppEntry> _apps = const [];
  String? _message = 'Chargement…';
  int _page = 0;
  double _last = 0;
  bool _active = true;

  int get _pages => max(1, (_apps.length / perPage).ceil());
  List<AppEntry> get _visible => _apps.skip(_page * perPage).take(perPage).toList();
  // La main est prioritaire ; sans main visible, on vise avec la tête.
  Offset get _cursor =>
      _mr.cursor(_eyeSize) ?? Offset(0.5 + _tracker.x * 0.47, 0.5 + _tracker.y * 0.47);

  int? get _hovered {
    for (final entry in targetRects(_visible.length).entries) {
      if (entry.value.contains(_cursor)) return entry.key;
    }
    return null;
  }

  void _onPinch() {
    final hit = _hovered;
    if (hit != null && _active && mounted) _activate(hit);
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    WakelockPlus.enable();
    _load();
    _mr.start();
    _subs.add(accelerometerEventStream().listen((e) {
      if (e.x.abs() > 5) _tracker.flip = e.x > 0 ? 1 : -1;
    }, onError: (_) {}));
    _subs.add(gyroscopeEventStream(samplingPeriod: SensorInterval.gameInterval)
        .listen(_onGyro, onError: (_) {
      setState(() => _message = 'Pas de gyroscope sur ce téléphone');
    }));
  }

  Future<void> _load() async {
    try {
      final apps = await loadApps();
      if (!mounted) return;
      setState(() {
        _apps = apps;
        _page = min(_page, _pages - 1);
        _message = apps.isEmpty ? 'Aucune application trouvée' : null;
      });
    } catch (e) {
      if (mounted) setState(() => _message = 'Erreur : $e');
    }
  }

  void _onGyro(GyroscopeEvent e) {
    final now = _clock.elapsedMicroseconds / 1e6;
    // Borné pour ignorer le trou après un retour d'arrière-plan.
    final dt = min(now - _last, 0.1);
    _last = now;
    if (!_active || !mounted) return;
    _tracker.update(e.x, e.y, dt);
    // Avec une main visible, seul le pincement valide.
    final hand = _mr.pointer.position != null;
    final fired = _gaze.update(hand ? null : _hovered, dt);
    if (fired != null) _activate(fired);
    setState(() {});
  }

  Future<void> _activate(int id) async {
    if (id == prevTarget) {
      _page = (_page - 1 + _pages) % _pages;
    } else if (id == nextTarget) {
      _page = (_page + 1) % _pages;
    } else if (id == recenterTarget) {
      _tracker.recenter();
    } else {
      final app = _visible[id];
      final ok = await openApp(app);
      if (!ok && mounted) setState(() => _message = 'Impossible d\'ouvrir ${app.name}');
      return;
    }
    _message = null;
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    _active = state == AppLifecycleState.resumed;
    if (_active) {
      _gaze.reset();
      _tracker.recenter();
      _load();
      _mr.start();
    } else if (state == AppLifecycleState.paused || state == AppLifecycleState.hidden) {
      _mr.stop();
    }
  }

  @override
  void dispose() {
    for (final s in _subs) {
      s.cancel();
    }
    WidgetsBinding.instance.removeObserver(this);
    _mr.dispose();
    WakelockPlus.disable();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    Widget eye() => Expanded(
          child: ClipRect(
            child: LayoutBuilder(builder: (context, box) {
              _eyeSize = box.biggest;
              final hand = _mr.pointer.position != null;
              return Stack(fit: StackFit.expand, children: [
                _mr.preview(),
                EyeView(
                  apps: _visible,
                  title: _message ?? 'Mes applications ${_page + 1}/$_pages',
                  cursor: _cursor,
                  target: hand ? _hovered : _gaze.target,
                  progress: hand ? (_mr.pointer.pinched ? 1 : 0) : _gaze.progress,
                ),
              ]);
            }),
          ),
        );
    return Scaffold(
      backgroundColor: Colors.black,
      // Toucher l'écran avant d'insérer le téléphone recentre la vue.
      body: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: _tracker.recenter,
        child: SafeArea(
          child: Row(children: [eye(), Container(width: 2, color: Colors.white24), eye()]),
        ),
      ),
    );
  }
}

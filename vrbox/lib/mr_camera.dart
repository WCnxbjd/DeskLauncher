import 'dart:math';

import 'package:camera/camera.dart';
import 'package:flutter/material.dart';
import 'package:hand_detection/hand_detection_native.dart'
    show Hand, HandDetector, HandLandmarkType, detectionSize, rotationForFrame;

import 'hand_pointer.dart';

/// Caméra arrière (réalité mixte) et suivi d'une main.
class MrCamera {
  MrCamera({required this.onPinch, required this.onError});

  final VoidCallback onPinch;
  final void Function(String message) onError;
  final pointer = HandPointer();

  CameraController? controller;
  Size _imageSize = Size.zero;
  HandDetector? _detector;
  bool _busy = false;
  // Les démarrages et arrêts sont enchaînés pour ne jamais se chevaucher.
  Future<void> _queue = Future.value();

  Future<void> start() => _queue = _queue.then((_) => _start());
  Future<void> stop() => _queue = _queue.then((_) => _stop());

  Future<void> _start() async {
    if (controller != null) return;
    CameraController? camera;
    try {
      _detector ??= await HandDetector.create(maxDetections: 1);
      final cameras = await availableCameras();
      final back = cameras.firstWhere(
        (c) => c.lensDirection == CameraLensDirection.back,
        orElse: () => cameras.first,
      );
      camera = CameraController(back, ResolutionPreset.medium,
          enableAudio: false, imageFormatGroup: ImageFormatGroup.yuv420);
      await camera.initialize();
      controller = camera;
      await camera.startImageStream(_onFrame);
    } catch (e) {
      controller = null;
      await camera?.dispose();
      onError('Caméra ou suivi des mains indisponible');
      debugPrint('MR : $e');
    }
  }

  Future<void> _stop() async {
    final camera = controller;
    controller = null;
    pointer.lost();
    if (camera == null) return;
    try {
      await camera.stopImageStream();
    } catch (_) {}
    await camera.dispose();
  }

  Future<void> _onFrame(CameraImage image) async {
    final camera = controller;
    final detector = _detector;
    // Les images arrivées pendant une analyse sont ignorées.
    if (_busy || camera == null || detector == null) return;
    _busy = true;
    try {
      final rotation = rotationForFrame(
        width: image.width,
        height: image.height,
        sensorOrientation: camera.description.sensorOrientation,
        isFrontCamera: false,
        deviceOrientation: camera.value.deviceOrientation,
      );
      final size = detectionSize(
          width: image.width, height: image.height, rotation: rotation, maxDim: 640);
      final hands = await detector.detectFromCameraImage(image, rotation: rotation, maxDim: 640);
      if (controller != camera) return;
      _imageSize = size;
      _track(hands);
    } catch (e) {
      debugPrint('MR : $e');
    } finally {
      _busy = false;
    }
  }

  void _track(List<Hand> hands) {
    if (hands.isEmpty) return pointer.lost();
    Point<double>? at(HandLandmarkType type) {
      final l = hands.first.getLandmark(type);
      return l == null ? null : Point(l.x, l.y);
    }

    final thumb = at(HandLandmarkType.thumbTip);
    final index = at(HandLandmarkType.indexFingerTip);
    final wrist = at(HandLandmarkType.wrist);
    final middle = at(HandLandmarkType.middleFingerMCP);
    if (thumb == null || index == null || wrist == null || middle == null) {
      return pointer.lost();
    }
    if (pointer.update(thumb: thumb, index: index, wrist: wrist, middleBase: middle)) {
      onPinch();
    }
  }

  /// Curseur de la main en fractions d'une vue de taille [view], avec le même
  /// recadrage « cover » que l'image de la caméra.
  Offset? cursor(Size view) {
    final p = pointer.position;
    if (p == null || _imageSize.isEmpty || view.isEmpty) return null;
    final scale = max(view.width / _imageSize.width, view.height / _imageSize.height);
    final x = (view.width - _imageSize.width * scale) / 2 + p.x * scale;
    final y = (view.height - _imageSize.height * scale) / 2 + p.y * scale;
    return Offset(x / view.width, y / view.height);
  }

  /// Image de la caméra remplissant la vue ; noir tant qu'elle n'est pas prête.
  Widget preview() {
    final camera = controller;
    final size = camera?.value.previewSize;
    if (camera == null || size == null) return const SizedBox.expand();
    return SizedBox.expand(
      child: FittedBox(
        fit: BoxFit.cover,
        clipBehavior: Clip.hardEdge,
        child: SizedBox(width: size.width, height: size.height, child: CameraPreview(camera)),
      ),
    );
  }

  Future<void> dispose() async {
    await stop();
    await _detector?.dispose();
    _detector = null;
  }
}

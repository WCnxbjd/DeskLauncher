import 'package:flutter/material.dart';

import 'apps.dart';

const columns = 3;
const rows = 2;
const perPage = columns * rows;

// Identifiants des boutons ; les cases d'applications vont de 0 à perPage - 1.
const prevTarget = 100;
const recenterTarget = 101;
const nextTarget = 102;

/// Zones de visée, en fractions de la vue d'un œil.
Map<int, Rect> targetRects(int appCount) => {
      for (var i = 0; i < appCount; i++)
        i: Rect.fromLTWH(0.05 + (i % columns) * 0.30, 0.14 + (i ~/ columns) * 0.30, 0.30, 0.30),
      prevTarget: const Rect.fromLTWH(0.05, 0.78, 0.25, 0.18),
      recenterTarget: const Rect.fromLTWH(0.375, 0.78, 0.25, 0.18),
      nextTarget: const Rect.fromLTWH(0.70, 0.78, 0.25, 0.18),
    };

/// Ce que voit un œil ; affiché deux fois côte à côte.
class EyeView extends StatelessWidget {
  const EyeView({
    super.key,
    required this.apps,
    required this.title,
    required this.cursor,
    required this.target,
    required this.progress,
  });

  final List<AppEntry> apps;
  final String title;

  /// Position du curseur, en fractions de la vue.
  final Offset cursor;
  final int? target;
  final double progress;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(builder: (context, box) {
      final w = box.maxWidth, h = box.maxHeight;
      final rects = targetRects(apps.length);

      Widget place(int id, Widget child) {
        final r = rects[id]!;
        return Positioned(
          left: r.left * w,
          top: r.top * h,
          width: r.width * w,
          height: r.height * h,
          child: Container(
            margin: const EdgeInsets.all(3),
            padding: const EdgeInsets.all(3),
            decoration: BoxDecoration(
              color: target == id ? const Color(0xFF2F6BFF) : const Color(0xFF1B1F2A),
              borderRadius: BorderRadius.circular(10),
            ),
            child: child,
          ),
        );
      }

      Widget label(String text) => Text(
            text,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            textScaler: TextScaler.noScaling,
            style: const TextStyle(color: Colors.white, fontSize: 11),
          );

      return Stack(children: [
        Positioned(top: h * 0.04, left: 0, right: 0, child: Center(child: label(title))),
        for (var i = 0; i < apps.length; i++)
          place(
            i,
            Column(children: [
              Expanded(
                child: apps[i].icon == null
                    ? const FittedBox(child: Icon(Icons.apps, color: Colors.white))
                    : Image.memory(apps[i].icon!, gaplessPlayback: true),
              ),
              label(apps[i].name),
            ]),
          ),
        place(prevTarget, Center(child: label('◀ Précédent'))),
        place(recenterTarget, Center(child: label('Recentrer'))),
        place(nextTarget, Center(child: label('Suivant ▶'))),
        Positioned(
          left: cursor.dx * w - 14,
          top: cursor.dy * h - 14,
          width: 28,
          height: 28,
          child: Stack(alignment: Alignment.center, children: [
            SizedBox.expand(
              child: CircularProgressIndicator(value: progress, color: Colors.amber, strokeWidth: 3),
            ),
            const CircleAvatar(radius: 4, backgroundColor: Colors.white),
          ]),
        ),
      ]);
    });
  }
}

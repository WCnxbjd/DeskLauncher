import 'dart:math';

import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vrbox/apps.dart';
import 'package:vrbox/gaze.dart';
import 'package:vrbox/hand_pointer.dart';
import 'package:vrbox/head_tracker.dart';
import 'package:vrbox/vr_view.dart';

void main() {
  test('le regard active une seule fois après le délai', () {
    final gaze = Gaze(dwell: 1);
    expect(gaze.update(3, 0.5), isNull);
    expect(gaze.update(3, 0.6), isNull);
    expect(gaze.update(3, 0.6), 3);
    expect(gaze.update(3, 5), isNull);
  });

  test('tourner la tête déplace le curseur, borné et recentrable', () {
    final tracker = HeadTracker();
    tracker.update(-1, 0, 0.1); // vers la droite
    expect(tracker.x, greaterThan(0));
    tracker.update(-100, 0, 1);
    expect(tracker.x, 1);
    tracker.recenter();
    expect(tracker.x, 0);
  });

  test('un pincement clique une seule fois, après une main ouverte', () {
    final hand = HandPointer();
    bool move(double gap) => hand.update(
        thumb: const Point(0, 0),
        index: Point(gap, 0),
        wrist: const Point(0, 0),
        middleBase: const Point(0, 100));
    expect(move(10), isFalse); // déjà pincée à l'apparition
    expect(move(80), isFalse);
    expect(move(10), isTrue);
    expect(move(10), isFalse);
    hand.lost();
    expect(hand.position, isNull);
  });

  testWidgets('la vue affiche les applications', (tester) async {
    await tester.pumpWidget(const MaterialApp(
      home: Scaffold(
        body: EyeView(
          apps: [AppEntry('Test', 'test://')],
          title: 'Mes applications',
          cursor: Offset(0.5, 0.5),
          target: null,
          progress: 0,
        ),
      ),
    ));
    expect(find.text('Test'), findsOneWidget);
  });
}

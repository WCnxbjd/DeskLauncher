/// Sélection par le regard : fixer une cible pendant [dwell] secondes.
class Gaze {
  Gaze({this.dwell = 2.0});

  final double dwell;
  int? _target;
  double _time = 0;
  bool _fired = false;

  int? get target => _target;
  double get progress => _target == null || _fired ? 0 : (_time / dwell).clamp(0, 1).toDouble();

  /// Retourne la cible activée, une seule fois par regard.
  int? update(int? target, double dt) {
    if (target != _target) {
      _target = target;
      _time = 0;
      _fired = false;
      return null;
    }
    if (target == null || _fired) return null;
    _time += dt;
    if (_time < dwell) return null;
    _fired = true;
    return target;
  }

  void reset() {
    _target = null;
    _time = 0;
    _fired = false;
  }
}

/// Convertit le gyroscope en position d'un curseur sur l'écran d'un œil.
///
/// Téléphone en paysage : l'axe x de l'appareil est vertical (lacet),
/// l'axe y est horizontal (tangage). [flip] vaut 1 si +x pointe vers le haut,
/// -1 si le téléphone est tourné dans l'autre sens.
class HeadTracker {
  HeadTracker({this.rangeX = 0.45, this.rangeY = 0.35});

  /// Angle (radians) entre le centre et le bord de l'écran.
  final double rangeX;
  final double rangeY;

  double _yaw = 0;
  double _pitch = 0;
  int flip = 1;

  /// Position entre -1 et 1 ; x vers la droite, y vers le bas.
  double get x => _yaw / rangeX;
  double get y => _pitch / rangeY;

  void update(double gx, double gy, double dt) {
    // Limité aux bords : le curseur revient dès qu'on tourne dans l'autre sens.
    _yaw = (_yaw - flip * gx * dt).clamp(-rangeX, rangeX).toDouble();
    _pitch = (_pitch + flip * gy * dt).clamp(-rangeY, rangeY).toDouble();
  }

  void recenter() {
    _yaw = 0;
    _pitch = 0;
  }
}

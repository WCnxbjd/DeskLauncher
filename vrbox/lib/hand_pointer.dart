import 'dart:math';

/// Transforme les points d'une main en curseur et en « clic » par pincement.
class HandPointer {
  /// Position entre le pouce et l'index, en pixels de l'image ; null sans main.
  Point<double>? position;
  bool pinched = false;

  // Il faut avoir vu la main ouverte avant d'accepter un pincement.
  bool _armed = false;

  /// Retourne true au moment précis où les doigts se pincent.
  /// La taille de la paume (poignet → base du majeur) sert d'échelle.
  bool update({
    required Point<double> thumb,
    required Point<double> index,
    required Point<double> wrist,
    required Point<double> middleBase,
  }) {
    position = Point((thumb.x + index.x) / 2, (thumb.y + index.y) / 2);
    final palm = wrist.distanceTo(middleBase);
    if (palm <= 0) return false;
    final gap = thumb.distanceTo(index) / palm;
    // Deux seuils pour éviter les clics répétés quand la main tremble.
    if (gap > 0.5) {
      pinched = false;
      _armed = true;
    } else if (gap < 0.3 && _armed) {
      pinched = true;
      _armed = false;
      return true;
    }
    return false;
  }

  void lost() {
    position = null;
    pinched = false;
    _armed = false;
  }
}

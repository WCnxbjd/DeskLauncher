import 'dart:io';

import 'package:flutter/services.dart';
import 'package:url_launcher/url_launcher.dart';

class AppEntry {
  const AppEntry(this.name, this.id, [this.icon]);

  final String name;

  /// Nom de paquet (Android) ou lien d'ouverture (iOS).
  final String id;
  final Uint8List? icon;
}

/// iOS interdit de lister les apps installées : ajoute ici celles que tu veux.
const iosApps = <AppEntry>[
  AppEntry('YouTube', 'youtube://'),
  AppEntry('Plans', 'maps://'),
  AppEntry('Musique', 'music://'),
  AppEntry('Photos', 'photos-redirect://'),
  AppEntry('Safari', 'https://www.google.com'),
  AppEntry('WhatsApp', 'whatsapp://'),
  AppEntry('Instagram', 'instagram://'),
  AppEntry('Spotify', 'spotify://'),
];

const _channel = MethodChannel('vrbox/apps');

Future<List<AppEntry>> loadApps() async {
  if (!Platform.isAndroid) return iosApps;
  final raw = await _channel.invokeListMethod<Map<Object?, Object?>>('list') ?? [];
  return [
    for (final a in raw)
      AppEntry(a['name'] as String, a['id'] as String, a['icon'] as Uint8List?),
  ];
}

Future<bool> openApp(AppEntry app) async {
  try {
    if (Platform.isAndroid) {
      return await _channel.invokeMethod<bool>('open', app.id) ?? false;
    }
    return await launchUrl(Uri.parse(app.id), mode: LaunchMode.externalApplication);
  } on PlatformException {
    return false;
  }
}

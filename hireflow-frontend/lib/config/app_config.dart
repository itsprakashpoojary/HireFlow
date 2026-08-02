/// API base URL for the Spring Boot backend.
///
/// Android emulator → use 10.0.2.2 instead of localhost
/// Physical device → use your PC's LAN IP (e.g. http://192.168.1.10:8080)
class AppConfig {
  static const String baseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://localhost:8080',
  );
}

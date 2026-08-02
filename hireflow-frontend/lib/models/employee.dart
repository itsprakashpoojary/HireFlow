import '../config/app_config.dart';

/// Domain model matching the backend EmployeeResponse JSON.
class Employee {
  final int id;
  final String name;
  final DateTime dob;
  final String email;
  final String phone;
  final String position;
  /// S3 object URL stored in MySQL (may be private / not browser-readable).
  final String photoUrl;
  final DateTime createdAt;

  const Employee({
    required this.id,
    required this.name,
    required this.dob,
    required this.email,
    required this.phone,
    required this.position,
    required this.photoUrl,
    required this.createdAt,
  });

  /// Display URL proxied by Spring Boot → S3 (works with private buckets).
  String get displayPhotoUrl =>
      '${AppConfig.baseUrl}/employees/$id/photo?v=${createdAt.millisecondsSinceEpoch}';

  factory Employee.fromJson(Map<String, dynamic> json) {
    return Employee(
      id: json['id'] as int,
      name: json['name'] as String,
      dob: DateTime.parse(json['dob'] as String),
      email: json['email'] as String,
      phone: json['phone'] as String,
      position: json['position'] as String,
      photoUrl: json['photoUrl'] as String,
      createdAt: DateTime.parse(json['createdAt'] as String),
    );
  }
}

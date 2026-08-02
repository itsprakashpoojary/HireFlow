import 'dart:convert';
import 'dart:typed_data';

import 'package:http/http.dart' as http;
import 'package:http_parser/http_parser.dart';
import 'package:image_picker/image_picker.dart';

import '../config/app_config.dart';
import '../models/employee.dart';

/// Networking layer — keeps all HTTP / multipart logic out of the UI.
///
/// Flutter UI → ApiService → REST → Spring Boot Controller → Service → MySQL / S3
///
/// Uses bytes (not dart:io File) so uploads work on Flutter Web.
class ApiService {
  ApiService({http.Client? client, String? baseUrl})
      : _client = client ?? http.Client(),
        _baseUrl = baseUrl ?? AppConfig.baseUrl;

  final http.Client _client;
  final String _baseUrl;

  Uri _uri(String path) => Uri.parse('$_baseUrl$path');

  /// POST /employees — multipart form with profile photo.
  Future<Employee> createEmployee({
    required String name,
    required DateTime dob,
    required String email,
    required String phone,
    required String position,
    required XFile photo,
    required Uint8List photoBytes,
  }) async {
    final request = http.MultipartRequest('POST', _uri('/employees'))
      ..fields['name'] = name
      ..fields['dob'] = _formatDate(dob)
      ..fields['email'] = email
      ..fields['phone'] = phone
      ..fields['position'] = position
      ..files.add(_photoPart(photo, photoBytes));

    final streamed = await _client.send(request);
    final response = await http.Response.fromStream(streamed);
    return _parseEmployee(response, successStatuses: {201, 200});
  }

  /// GET /employees
  Future<List<Employee>> getEmployees() async {
    final response = await _client.get(_uri('/employees'));
    final body = _decode(response, successStatuses: {200});
    final list = body['data'] as List<dynamic>? ?? [];
    return list
        .map((e) => Employee.fromJson(e as Map<String, dynamic>))
        .toList();
  }

  /// GET /employees/{id}
  Future<Employee> getEmployee(int id) async {
    final response = await _client.get(_uri('/employees/$id'));
    return _parseEmployee(response, successStatuses: {200});
  }

  /// PUT /employees/{id} — photo is optional.
  Future<Employee> updateEmployee({
    required int id,
    required String name,
    required DateTime dob,
    required String email,
    required String phone,
    required String position,
    XFile? photo,
    Uint8List? photoBytes,
  }) async {
    final request = http.MultipartRequest('PUT', _uri('/employees/$id'))
      ..fields['name'] = name
      ..fields['dob'] = _formatDate(dob)
      ..fields['email'] = email
      ..fields['phone'] = phone
      ..fields['position'] = position;

    if (photo != null && photoBytes != null) {
      request.files.add(_photoPart(photo, photoBytes));
    }

    final streamed = await _client.send(request);
    final response = await http.Response.fromStream(streamed);
    return _parseEmployee(response, successStatuses: {200});
  }

  /// DELETE /employees/{id}
  Future<void> deleteEmployee(int id) async {
    final response = await _client.delete(_uri('/employees/$id'));
    _decode(response, successStatuses: {200});
  }

  http.MultipartFile _photoPart(XFile photo, Uint8List bytes) {
    final filename = _fileName(photo);
    return http.MultipartFile.fromBytes(
      'photo',
      bytes,
      filename: filename,
      // Web often omits mimeType; without this Spring sees application/octet-stream
      contentType: _mediaType(photo, filename),
    );
  }

  String _fileName(XFile photo) {
    final name = photo.name.trim();
    if (name.isNotEmpty) return name;
    final path = photo.path;
    final slash = path.replaceAll('\\', '/').split('/').last;
    return slash.isNotEmpty ? slash : 'photo.png';
  }

  MediaType _mediaType(XFile photo, String filename) {
    final mime = photo.mimeType?.toLowerCase();
    if (mime != null && mime.startsWith('image/')) {
      final parts = mime.split('/');
      if (parts.length == 2 && parts[1].isNotEmpty) {
        return MediaType(parts[0], parts[1]);
      }
    }

    final lower = filename.toLowerCase();
    if (lower.endsWith('.png')) return MediaType('image', 'png');
    if (lower.endsWith('.jpg') || lower.endsWith('.jpeg')) {
      return MediaType('image', 'jpeg');
    }
    if (lower.endsWith('.webp')) return MediaType('image', 'webp');
    if (lower.endsWith('.gif')) return MediaType('image', 'gif');
    return MediaType('image', 'png');
  }

  Employee _parseEmployee(
    http.Response response, {
    required Set<int> successStatuses,
  }) {
    final body = _decode(response, successStatuses: successStatuses);
    return Employee.fromJson(body['data'] as Map<String, dynamic>);
  }

  Map<String, dynamic> _decode(
    http.Response response, {
    required Set<int> successStatuses,
  }) {
    Map<String, dynamic> body;
    try {
      body = jsonDecode(response.body) as Map<String, dynamic>;
    } catch (_) {
      throw ApiException(
        'Invalid server response (${response.statusCode})',
        statusCode: response.statusCode,
      );
    }

    if (!successStatuses.contains(response.statusCode) ||
        body['success'] != true) {
      throw ApiException(
        body['message']?.toString() ?? 'Request failed',
        statusCode: response.statusCode,
      );
    }
    return body;
  }

  String _formatDate(DateTime date) {
    final y = date.year.toString().padLeft(4, '0');
    final m = date.month.toString().padLeft(2, '0');
    final d = date.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }
}

class ApiException implements Exception {
  ApiException(this.message, {this.statusCode});

  final String message;
  final int? statusCode;

  @override
  String toString() => message;
}

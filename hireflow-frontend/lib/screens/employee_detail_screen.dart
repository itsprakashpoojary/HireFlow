import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

import '../models/employee.dart';
import '../services/api_service.dart';

/// Full application detail — loads GET /employees/{id}.
class EmployeeDetailScreen extends StatefulWidget {
  const EmployeeDetailScreen({super.key, required this.employeeId});

  final int employeeId;

  @override
  State<EmployeeDetailScreen> createState() => _EmployeeDetailScreenState();
}

class _EmployeeDetailScreenState extends State<EmployeeDetailScreen> {
  final _api = ApiService();
  late Future<Employee> _future;

  @override
  void initState() {
    super.initState();
    _future = _api.getEmployee(widget.employeeId);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Application Detail')),
      body: FutureBuilder<Employee>(
        future: _future,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            return Center(child: Text(snapshot.error.toString()));
          }

          final e = snapshot.data!;
          final dateFmt = DateFormat.yMMMMd();
          final dateTimeFmt = DateFormat.yMMMd().add_jm();

          return ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Center(
                child: ClipOval(
                  child: Image.network(
                    e.displayPhotoUrl,
                    width: 140,
                    height: 140,
                    fit: BoxFit.cover,
                    errorBuilder: (_, error, stackTrace) => Container(
                      width: 140,
                      height: 140,
                      color: Colors.grey.shade300,
                      alignment: Alignment.center,
                      child: const Icon(Icons.person, size: 64),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 24),
              _DetailRow(label: 'Name', value: e.name),
              _DetailRow(label: 'Date of Birth', value: dateFmt.format(e.dob)),
              _DetailRow(label: 'Email', value: e.email),
              _DetailRow(label: 'Phone', value: e.phone),
              _DetailRow(label: 'Position', value: e.position),
              _DetailRow(
                label: 'Created',
                value: dateTimeFmt.format(e.createdAt.toLocal()),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: theme.textTheme.labelMedium?.copyWith(
              color: theme.colorScheme.onSurfaceVariant,
            ),
          ),
          const SizedBox(height: 4),
          Text(value, style: theme.textTheme.titleMedium),
        ],
      ),
    );
  }
}

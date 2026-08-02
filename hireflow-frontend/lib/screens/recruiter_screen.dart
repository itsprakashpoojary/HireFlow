import 'package:flutter/material.dart';

import '../models/employee.dart';
import '../services/api_service.dart';
import '../widgets/employee_list_tile.dart';
import 'employee_detail_screen.dart';

/// Recruiter list — loads GET /employees and opens detail on tap.
class RecruiterScreen extends StatefulWidget {
  const RecruiterScreen({super.key});

  @override
  State<RecruiterScreen> createState() => _RecruiterScreenState();
}

class _RecruiterScreenState extends State<RecruiterScreen> {
  final _api = ApiService();
  late Future<List<Employee>> _future;

  @override
  void initState() {
    super.initState();
    _future = _api.getEmployees();
  }

  Future<void> _refresh() async {
    setState(() {
      _future = _api.getEmployees();
    });
    await _future;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Applications'),
        actions: [
          IconButton(
            tooltip: 'Refresh',
            onPressed: _refresh,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: FutureBuilder<List<Employee>>(
        future: _future,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            return Center(
              child: Padding(
                padding: const EdgeInsets.all(24),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      snapshot.error.toString(),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 12),
                    FilledButton(
                      onPressed: _refresh,
                      child: const Text('Retry'),
                    ),
                  ],
                ),
              ),
            );
          }

          final employees = snapshot.data ?? [];
          if (employees.isEmpty) {
            return const Center(child: Text('No applications yet.'));
          }

          return RefreshIndicator(
            onRefresh: _refresh,
            child: ListView.separated(
              padding: const EdgeInsets.symmetric(vertical: 8),
              itemCount: employees.length,
              separatorBuilder: (_, index) => const Divider(height: 1),
              itemBuilder: (context, index) {
                final employee = employees[index];
                return EmployeeListTile(
                  employee: employee,
                  onTap: () {
                    Navigator.of(context).push(
                      MaterialPageRoute(
                        builder: (_) =>
                            EmployeeDetailScreen(employeeId: employee.id),
                      ),
                    );
                  },
                );
              },
            ),
          );
        },
      ),
    );
  }
}

import 'package:flutter/material.dart';

import '../models/employee.dart';

/// One row in the recruiter list: photo, name, position, email.
class EmployeeListTile extends StatelessWidget {
  const EmployeeListTile({
    super.key,
    required this.employee,
    required this.onTap,
  });

  final Employee employee;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return ListTile(
      onTap: onTap,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      leading: ClipOval(
        child: Image.network(
          employee.displayPhotoUrl,
          width: 56,
          height: 56,
          fit: BoxFit.cover,
          errorBuilder: (context, error, stackTrace) => Container(
            width: 56,
            height: 56,
            color: Colors.grey.shade200,
            alignment: Alignment.center,
            child: Icon(Icons.person, color: Colors.grey.shade600),
          ),
        ),
      ),
      title: Text(
        employee.name,
        style: const TextStyle(fontWeight: FontWeight.w600),
      ),
      subtitle: Text('${employee.position}\n${employee.email}'),
      isThreeLine: true,
      trailing: const Icon(Icons.chevron_right),
    );
  }
}

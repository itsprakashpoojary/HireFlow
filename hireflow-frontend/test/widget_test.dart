import 'package:flutter_test/flutter_test.dart';
import 'package:hireflow_frontend/main.dart';

void main() {
  testWidgets('Home screen shows HireFlow and role buttons', (tester) async {
    await tester.pumpWidget(const HireFlowApp());
    expect(find.text('HireFlow'), findsOneWidget);
    expect(find.text("I'm an Employee"), findsOneWidget);
    expect(find.text("I'm a Recruiter"), findsOneWidget);
  });
}

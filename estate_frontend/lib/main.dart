import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';
import 'providers/auth_provider.dart';
import 'providers/complaint_provider.dart';
import 'screens/auth/login_screen.dart';
import 'screens/manager/manager_dashboard.dart';
import 'screens/resident/resident_dashboard.dart';
import 'screens/resident/create_complaint_screen.dart';
import 'screens/staff/staff_dashboard.dart';
import 'providers/attendance_provider.dart';

void main() {
  runApp(const MyApp());
}

final _router = GoRouter(
  initialLocation: '/login',
  routes: [
    GoRoute(
      path: '/login',
      builder: (context, state) => const LoginScreen(),
    ),
    GoRoute(
      path: '/manager',
      builder: (context, state) => const ManagerDashboard(),
    ),
    GoRoute(
      path: '/resident',
      builder: (context, state) => const ResidentDashboard(),
      routes: [
        GoRoute(
          path: 'create-complaint',
          builder: (context, state) => const CreateComplaintScreen(),
        ),
      ],
    ),
    GoRoute(
      path: '/staff',
      builder: (context, state) => const StaffDashboard(),
    ),
  ],
);

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => AuthProvider()),
        ChangeNotifierProvider(create: (_) => ComplaintProvider()),
        ChangeNotifierProvider(create: (_) => AttendanceProvider()),
      ],
      child: MaterialApp.router(
        title: 'Estate Management',
        theme: ThemeData(
          colorScheme: ColorScheme.fromSeed(seedColor: Colors.blue),
          useMaterial3: true,
        ),
        routerConfig: _router,
      ),
    );
  }
}

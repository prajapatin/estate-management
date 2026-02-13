class ApiConstants {
  // Use 10.0.2.2 for Android emulator, localhost for iOS simulator/web
  // For physical device, use your machine's IP address
  static const String baseUrl = 'http://localhost:8080/api';
  
  static const String login = '$baseUrl/users/login';
  static const String register = '$baseUrl/users/register';
  static const String complaints = '$baseUrl/complaints';
  static const String attendance = '$baseUrl/attendance';
  static const String leaves = '$baseUrl/leaves';
}

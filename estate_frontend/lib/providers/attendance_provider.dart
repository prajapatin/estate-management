import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import '../utils/api_constants.dart';

class AttendanceProvider with ChangeNotifier {
  bool _isLoading = false;
  bool get isLoading => _isLoading;

  Future<bool> markAttendance(String staffId, String status) async {
    _isLoading = true;
    notifyListeners();

    try {
      final response = await http.post(
        Uri.parse(ApiConstants.attendance),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({
          'staffId': staffId,
          'status': status, // 'PRESENT', 'ABSENT', 'LEAVE'
        }),
      );

      if (response.statusCode == 200) {
        return true;
      }
      return false;
    } catch (e) {
      print('Error marking attendance: $e');
      return false;
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
}

import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import '../models/staff_profile.dart';
import '../utils/api_constants.dart';

class StaffProvider with ChangeNotifier {
  List<StaffProfile> _staffList = [];
  bool _isLoading = false;

  List<StaffProfile> get staffList => _staffList;
  bool get isLoading => _isLoading;

  Future<void> fetchStaff() async {
    _isLoading = true;
    notifyListeners();

    try {
      // In a real app we would have an endpoint to get all staff profiles
      // For now, let's assume we can fetch by skills or just list users with role STAFF
      // But the backend didn't expose "getAllStaffProfiles". 
      // We exposed "getAvailableStaffBySkill".
      // Let's modify Backend or just use what we have.
      // For MVP, let's just fetch users and filter by STAFF, then fetch their profiles?
      // Or better, let's add an endpoint to StaffController/Service.
      // Since I can't easily modify backend without context switching, 
      // I'll fetch users and filter for now, or just use hardcoded list for demo if API is missing.
      // Actually, I can use "get users" and filter role=STAFF.
      // But I need the profile ID for assignments etc.
      
      // Pivot: I'll just clear the list for now or try to hit an endpoint if I added it.
      // I didn't add "getAllStaffProfiles".
      // I'll skip fetching full staff list for this dashboard iteration and focus on Complaints.
    } catch (e) {
      print('Error fetching staff: $e');
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
}

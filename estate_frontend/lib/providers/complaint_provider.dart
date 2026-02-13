import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import '../models/complaint.dart';
import '../models/user.dart';
import '../utils/api_constants.dart';

class ComplaintProvider with ChangeNotifier {
  List<Complaint> _complaints = [];
  bool _isLoading = false;

  List<Complaint> get complaints => _complaints;
  bool get isLoading => _isLoading;

  Future<void> fetchComplaints() async {
    _isLoading = true;
    notifyListeners();

    try {
      final response = await http.get(Uri.parse(ApiConstants.complaints));
      if (response.statusCode == 200) {
        final List<dynamic> data = jsonDecode(response.body);
        _complaints = data.map((json) => Complaint.fromJson(json)).toList();
      }
    } catch (e) {
      print('Error fetching complaints: $e');
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<bool> createComplaint(String title, String description, User resident, String priority, String? skill) async {
    try {
      final body = {
        'title': title,
        'description': description,
        'resident': {'id': resident.id},
        'priority': priority,
        if (skill != null) 'requiredSkill': skill,
      };

      final response = await http.post(
        Uri.parse(ApiConstants.complaints),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode(body),
      );

      if (response.statusCode == 200) {
        final newComplaint = Complaint.fromJson(jsonDecode(response.body));
        _complaints.add(newComplaint);
        notifyListeners();
        return true;
      }
      return false;
    } catch (e) {
      return false;
    }
  }
  
  Future<void> updatePriority(String id, String priority) async {
     try {
       final response = await http.patch(
         Uri.parse('${ApiConstants.complaints}/$id/priority?priority=$priority'),
       );
       if (response.statusCode == 200) {
         fetchComplaints(); // Refresh list
       }
     } catch (e) {
       print(e);
     }
  }

  Future<void> assignStaff(String complaintId, String staffId) async {
    try {
      final response = await http.patch(
        Uri.parse('${ApiConstants.complaints}/$complaintId/assign?staffId=$staffId'),
      );
      if (response.statusCode == 200) {
        fetchComplaints(); // Refresh list
      }
    } catch (e) {
      print('Error assigning staff: $e');
    }
  }
}

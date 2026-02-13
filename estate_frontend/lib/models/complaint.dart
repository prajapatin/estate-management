import 'user.dart';

class Complaint {
  final String id;
  final String title;
  final String description;
  final User resident;
  final User? assignedStaff;
  final String status; // OPEN, IN_PROGRESS, RESOLVED
  final String priority; // LOW, MEDIUM, HIGH, CRITICAL
  final String? requiredSkill;

  Complaint({
    required this.id,
    required this.title,
    required this.description,
    required this.resident,
    this.assignedStaff,
    required this.status,
    required this.priority,
    this.requiredSkill,
  });

  factory Complaint.fromJson(Map<String, dynamic> json) {
    return Complaint(
      id: json['id'],
      title: json['title'],
      description: json['description'],
      resident: User.fromJson(json['resident']),
      assignedStaff: json['assignedStaff'] != null
          ? User.fromJson(json['assignedStaff'])
          : null,
      status: json['status'],
      priority: json['priority'],
      requiredSkill: json['requiredSkill'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'title': title,
      'description': description,
      'resident': resident.toJson(),
      'requiredSkill': requiredSkill,
      'priority': priority,
    };
  }
}

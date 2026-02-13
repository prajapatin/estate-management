import 'user.dart';

class StaffProfile {
  final String id;
  final User user;
  final List<String> skills;
  final bool isAvailable;

  StaffProfile({
    required this.id,
    required this.user,
    required this.skills,
    required this.isAvailable,
  });

  factory StaffProfile.fromJson(Map<String, dynamic> json) {
    return StaffProfile(
      id: json['id'],
      user: User.fromJson(json['user']),
      skills: List<String>.from(json['skills']),
      isAvailable: json['isAvailable'],
    );
  }
}

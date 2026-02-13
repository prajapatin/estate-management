import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';
import '../../providers/auth_provider.dart';
import '../../providers/complaint_provider.dart';
import '../../models/complaint.dart';
import '../../models/user.dart';
import '../../widgets/responsive_wrapper.dart';

class ManagerDashboard extends StatefulWidget {
  const ManagerDashboard({super.key});

  @override
  State<ManagerDashboard> createState() => _ManagerDashboardState();
}

class _ManagerDashboardState extends State<ManagerDashboard> {
  @override
  void initState() {
    super.initState();
    Future.microtask(() =>
        Provider.of<ComplaintProvider>(context, listen: false).fetchComplaints());
  }

  @override
  Widget build(BuildContext context) {
    final auth = Provider.of<AuthProvider>(context);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('Manager Dashboard'),
        actions: [
          IconButton(
            icon: const Icon(Icons.logout),
            onPressed: () {
              auth.logout();
              context.go('/login');
            },
          ),
        ],
      ),
      body: Consumer<ComplaintProvider>(
        builder: (context, provider, _) { 
          return ResponsiveWrapper(
            child: LayoutBuilder(
              builder: (context, constraints) {
                final isDesktop = ResponsiveWrapper.isDesktop(context);
                
                if (isDesktop) {
                  return GridView.builder(
                    padding: const EdgeInsets.all(16),
                    gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: 3,
                      childAspectRatio: 1.5,
                      crossAxisSpacing: 16,
                      mainAxisSpacing: 16,
                    ),
                    itemCount: provider.complaints.length,
                    itemBuilder: (context, index) => _buildComplaintCard(provider.complaints[index], provider),
                  );
                }

                return ListView.builder(
                  itemCount: provider.complaints.length,
                  itemBuilder: (context, index) {
                    return Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                      child: _buildComplaintCard(provider.complaints[index], provider),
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

  Widget _buildComplaintCard(Complaint complaint, ComplaintProvider provider) {
    return Card(
      elevation: 2,
      child: ListTile(
        title: Text(complaint.title, style: const TextStyle(fontWeight: FontWeight.bold)),
        subtitle: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            const SizedBox(height: 8),
            Text('Status: ${complaint.status}'),
            Text('Priority: ${complaint.priority}'),
            Text('Assigned to: ${complaint.assignedStaff?.name ?? "Unassigned"}'),
          ],
        ),
        trailing: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            IconButton(
              icon: const Icon(Icons.person_add),
              tooltip: 'Assign Staff',
              onPressed: () => _showAssignDialog(context, complaint, provider),
            ),
            PopupMenuButton<String>(
              onSelected: (value) {
                provider.updatePriority(complaint.id, value);
              },
              itemBuilder: (context) => [
                const PopupMenuItem(value: 'LOW', child: Text('Low')),
                const PopupMenuItem(value: 'MEDIUM', child: Text('Medium')),
                const PopupMenuItem(value: 'HIGH', child: Text('High')),
                const PopupMenuItem(value: 'CRITICAL', child: Text('Critical')),
              ],
              icon: const Icon(Icons.more_vert),
            ),
          ],
        ),
      ),
    );
  }

  void _showAssignDialog(BuildContext context, Complaint complaint, ComplaintProvider provider) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Assign Staff'),
        content: FutureBuilder<List<User>>(
          future: Provider.of<AuthProvider>(context, listen: false).fetchStaff(),
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const SizedBox(height: 100, child: Center(child: CircularProgressIndicator()));
            }
            if (snapshot.hasError) {
              return Text('Error: ${snapshot.error}');
            }
            final staffList = snapshot.data ?? [];
            if (staffList.isEmpty) {
              return const Text('No staff members found.');
            }

            return SizedBox(
              width: double.maxFinite,
              child: ListView.builder(
                shrinkWrap: true,
                itemCount: staffList.length,
                itemBuilder: (context, index) {
                  final staff = staffList[index];
                  return ListTile(
                    title: Text(staff.name),
                    subtitle: Text(staff.email),
                    onTap: () async {
                      await provider.assignStaff(complaint.id, staff.id);
                      if (context.mounted) {
                        Navigator.pop(context);
                        ScaffoldMessenger.of(context).showSnackBar(
                          SnackBar(content: Text('Assigned to ${staff.name}')),
                        );
                      }
                    },
                  );
                },
              ),
            );
          },
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
        ],
      ),
    );
  }
}

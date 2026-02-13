import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';
import '../../providers/auth_provider.dart';
import '../../providers/complaint_provider.dart';
import '../../widgets/responsive_wrapper.dart';

class ResidentDashboard extends StatefulWidget {
  const ResidentDashboard({super.key});

  @override
  State<ResidentDashboard> createState() => _ResidentDashboardState();
}

class _ResidentDashboardState extends State<ResidentDashboard> {
  @override
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      Provider.of<ComplaintProvider>(context, listen: false).fetchComplaints();
    });
  }

  @override
  Widget build(BuildContext context) {
    final auth = Provider.of<AuthProvider>(context);
    final user = auth.user;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Resident Dashboard'),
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
          if (provider.isLoading) {
            return const Center(child: CircularProgressIndicator());
          }
          
          // Client-side filtering for MVP
          final myComplaints = provider.complaints
              .where((c) => c.resident.id == user?.id)
              .toList();

          if (myComplaints.isEmpty) {
            return const Center(child: Text('No complaints logged yet.'));
          }

          return ResponsiveWrapper(
            child: LayoutBuilder(
              builder: (context, constraints) {
                final isDesktop = ResponsiveWrapper.isDesktop(context);
                
                if (isDesktop) {
                  return GridView.builder(
                    padding: const EdgeInsets.all(16),
                    gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: 3,
                      childAspectRatio: 2.0,
                      crossAxisSpacing: 16,
                      mainAxisSpacing: 16,
                    ),
                    itemCount: myComplaints.length,
                    itemBuilder: (context, index) {
                      final complaint = myComplaints[index];
                      return Card(
                        child: Padding(
                          padding: const EdgeInsets.all(12.0),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(complaint.title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                              const SizedBox(height: 8),
                              Text('Status: ${complaint.status}'),
                              Text('Assigned: ${complaint.assignedStaff?.name ?? "Pending"}'),
                            ],
                          ),
                        ),
                      );
                    },
                  );
                }

                return ListView.builder(
                  itemCount: myComplaints.length,
                  itemBuilder: (context, index) {
                    final complaint = myComplaints[index];
                    return Card(
                      child: ListTile(
                        title: Text(complaint.title),
                        subtitle: Text('Status: ${complaint.status}\nAssigned: ${complaint.assignedStaff?.name ?? "Pending"}'),
                        isThreeLine: true,
                      ),
                    );
                  },
                );
              },
            ),
          );
        },
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => context.push('/resident/create-complaint'),
        child: const Icon(Icons.add),
      ),
    );
  }
}

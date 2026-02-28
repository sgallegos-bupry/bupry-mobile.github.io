import 'package:flutter/material.dart';
import '../models/log_model.dart';
import '../widgets/status_icon.dart';
import 'package:flutter/services.dart';

class HomeScreen extends StatelessWidget {
  final List<DataSourceLog> logs;
  final VoidCallback onRefresh;
  final VoidCallback onOpenDrawer;

  const HomeScreen({
    super.key,
    required this.logs,
    required this.onRefresh,
    required this.onOpenDrawer,
  });

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF4F7F9),
      appBar: AppBar(
        title: Row(
          children: [
            const Text("bupry", style: TextStyle(fontWeight: FontWeight.bold, color: Colors.white)),
            Text(".ai", style: TextStyle(fontWeight: FontWeight.bold, color: Colors.cyanAccent[400])),
          ],
        ),
        backgroundColor: const Color(0xFF003E7E),
        leading: IconButton(
          icon: const Icon(Icons.menu, color: Colors.white),
          onPressed: onOpenDrawer,
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh, color: Colors.white),
            onPressed: onRefresh,
          ),
        ],
      ),
      body: Column(
        children: [
          Container(
            width: double.infinity,
            color: Colors.white,
            padding: const EdgeInsets.all(16),
            child: const Text(
              "Administrador de SAP",
              style: TextStyle(
                color: Color(0xFF003E7E),
                fontWeight: FontWeight.bold,
                fontSize: 18,
              ),
            ),
          ),
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              itemCount: logs.length,
              itemBuilder: (context, index) {
                final log = logs[index];
                return Card(
                  margin: const EdgeInsets.symmetric(vertical: 8),
                  color: Colors.white,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(8),
                    side: const BorderSide(color: Color(0xFFE0E0E0)),
                  ),
                  elevation: 2,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            StatusIcon(estado: log.estado.toLowerCase()),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Text(
                                log.nombre,
                                style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
                              ),
                            ),
                            IconButton(
                              icon: const Icon(Icons.copy, size: 20),
                              onPressed: () {
                                Clipboard.setData(ClipboardData(text: "Log: ${log.nombre}\nEstado: ${log.estado}\nMensaje: ${log.mensaje}"));
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(content: Text("Copiado al portapapeles")),
                                );
                              },
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Text(log.configuracion, style: const TextStyle(color: Colors.grey, fontSize: 12)),
                        const SizedBox(height: 8),
                        const Divider(color: Color(0xFFE0E0E0)),
                        const SizedBox(height: 8),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              log.estado.toUpperCase(),
                              style: TextStyle(
                                fontWeight: FontWeight.bold,
                                color: _getStatusColor(log.estado),
                              ),
                            ),
                            Text(
                              log.fechaInicio.replaceAll('T', ' ').substring(0, 16),
                              style: const TextStyle(color: Colors.grey, fontSize: 12),
                            ),
                          ],
                        ),
                        if (log.mensaje.isNotEmpty) ...[
                          const SizedBox(height: 4),
                          Text(log.mensaje, style: const TextStyle(fontSize: 12, color: Colors.blueGrey)),
                        ]
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  Color _getStatusColor(String estado) {
    switch (estado.toLowerCase()) {
      case 'error': return Colors.red;
      case 'complete': return Colors.green;
      case 'active': return Colors.amber;
      case 'stoped': return Colors.blue;
      default: return Colors.grey;
    }
  }
}

import 'dart:convert';
import 'package:flutter/material.dart';
import '../services/api_service.dart';
import 'package:sqflite/sqflite.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  final List<TextEditingController> _urlControllers = [];
  final List<MapEntry<TextEditingController, TextEditingController>> _headerControllers = [];
  final _timeoutController = TextEditingController(text: "1");
  bool _isLoading = true;

  @override
  void initState() {
    super.initState();
    _loadConfig();
  }

  Future<void> _loadConfig() async {
    final db = await DbHelper.getDatabase();
    final List<Map<String, dynamic>> maps = await db.query('config', where: 'id = 1');
    
    if (maps.isNotEmpty) {
      final config = maps.first;
      final List<dynamic> urlParts = jsonDecode(config['urlParts']);
      final Map<String, dynamic> headers = jsonDecode(config['headers']);
      
      setState(() {
        for (var part in urlParts) {
          _urlControllers.add(TextEditingController(text: part.toString()));
        }
        headers.forEach((key, value) {
          _headerControllers.add(MapEntry(
            TextEditingController(text: key),
            TextEditingController(text: value.toString()),
          ));
        });
        _timeoutController.text = config['timeout'].toString();
        _isLoading = false;
      });
    } else {
      setState(() {
        _urlControllers.add(TextEditingController());
        _isLoading = false;
      });
    }
  }

  Future<void> _saveConfig() async {
    final db = await DbHelper.getDatabase();
    final urlParts = _urlControllers.map((c) => c.text).toList();
    final headers = {for (var e in _headerControllers) e.key.text: e.value.text};
    
    await db.insert(
      'config',
      {
        'id': 1,
        'urlParts': jsonEncode(urlParts),
        'headers': jsonEncode(headers),
        'timeout': int.tryParse(_timeoutController.text) ?? 1,
      },
      conflictAlgorithm: ConflictStrategy.replace,
    );
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text("Configuración guardada")),
      );
      Navigator.pop(context);
    }
  }

  String get _urlPreview => _urlControllers.map((c) => c.text).join("");

  @override
  Widget build(BuildContext context) {
    if (_isLoading) return const Scaffold(body: Center(child: CircularProgressIndicator()));

    return Scaffold(
      backgroundColor: const Color(0xFF1E1E1E),
      appBar: AppBar(
        title: const Text("Configuración", style: TextStyle(color: Colors.white)),
        backgroundColor: const Color(0xFF2D2D2D),
        iconTheme: const IconThemeData(color: Colors.white),
      ),
      body: Column(
        children: [
          Expanded(
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                const Text("Partes de la URL", style: TextStyle(color: Colors.white, fontSize: 18, fontWeight: FontWeight.bold)),
                const SizedBox(height: 8),
                ..._urlControllers.asMap().entries.map((entry) {
                  return Padding(
                    padding: const EdgeInsets.symmetric(vertical: 4),
                    child: Row(
                      children: [
                        Expanded(
                          child: TextField(
                            controller: entry.value,
                            onChanged: (_) => setState(() {}),
                            style: const TextStyle(color: Colors.white),
                            decoration: InputDecoration(
                              filled: true,
                              fillColor: const Color(0xFF2D2D2D),
                              border: OutlineInputBorder(borderRadius: BorderRadius.circular(4)),
                            ),
                          ),
                        ),
                        IconButton(
                          icon: const Icon(Icons.delete, color: Colors.red),
                          onPressed: () => setState(() => _urlControllers.removeAt(entry.key)),
                        ),
                      ],
                    ),
                  );
                }),
                ElevatedButton(
                  onPressed: () => setState(() => _urlControllers.add(TextEditingController())),
                  child: const Text("Agregar elemento"),
                ),
                const SizedBox(height: 24),
                const Text("Vista previa de la URL", style: TextStyle(color: Colors.white, fontSize: 16, fontWeight: FontWeight.bold)),
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  margin: const EdgeInsets.symmetric(vertical: 8),
                  decoration: BoxDecoration(color: const Color(0xFF2D2D2D), borderRadius: BorderRadius.circular(4)),
                  child: Text(_urlPreview, style: const TextStyle(color: Colors.cyanAccent, fontSize: 12)),
                ),
                const SizedBox(height: 24),
                const Text("Tiempo de espera (minutos)", style: TextStyle(color: Colors.white, fontSize: 16, fontWeight: FontWeight.bold)),
                TextField(
                  controller: _timeoutController,
                  keyboardType: TextInputType.number,
                  style: const TextStyle(color: Colors.white),
                  decoration: InputDecoration(
                    filled: true,
                    fillColor: const Color(0xFF2D2D2D),
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(4)),
                  ),
                ),
                const SizedBox(height: 24),
                const Text("Parámetros de encabezado", style: TextStyle(color: Colors.white, fontSize: 18, fontWeight: FontWeight.bold)),
                ..._headerControllers.asMap().entries.map((entry) {
                  return Padding(
                    padding: const EdgeInsets.symmetric(vertical: 4),
                    child: Row(
                      children: [
                        Expanded(
                          flex: 2,
                          child: TextField(
                            controller: entry.value.key,
                            style: const TextStyle(color: Colors.white),
                            decoration: const InputDecoration(hintText: "Key", hintStyle: TextStyle(color: Colors.grey)),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          flex: 3,
                          child: TextField(
                            controller: entry.value.value,
                            style: const TextStyle(color: Colors.white),
                            decoration: const InputDecoration(hintText: "Value", hintStyle: TextStyle(color: Colors.grey)),
                          ),
                        ),
                        IconButton(
                          icon: const Icon(Icons.delete, color: Colors.red),
                          onPressed: () => setState(() => _headerControllers.removeAt(entry.key)),
                        ),
                      ],
                    ),
                  );
                }),
                ElevatedButton(
                  onPressed: () => setState(() => _headerControllers.add(MapEntry(TextEditingController(), TextEditingController()))),
                  child: const Text("Agregar encabezado"),
                ),
              ],
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(16),
            child: SizedBox(
              width: double.infinity,
              height: 50,
              child: ElevatedButton(
                onPressed: _saveConfig,
                style: ElevatedButton.styleFrom(backgroundColor: const Color(0xFF003E7E)),
                child: const Text("Guardar y Volver", style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold)),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

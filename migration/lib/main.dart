import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'screens/login_screen.dart';
import 'screens/home_screen.dart';
import 'screens/settings_screen.dart';
import 'services/api_service.dart';
import 'models/log_model.dart';

void main() {
  runApp(
    MultiProvider(
      providers: [
        Provider(create: (_) => ApiService()),
        ChangeNotifierProvider(create: (_) => AppState()),
      ],
      child: const BupryApp(),
    ),
  );
}

class AppState with ChangeNotifier {
  List<DataSourceLog> logs = [];
  bool isLoading = false;
  String? errorMessage;

  void setLogs(List<DataSourceLog> newLogs) {
    logs = newLogs;
    isLoading = false;
    errorMessage = null;
    notifyListeners();
  }

  void setLoading(bool loading) {
    isLoading = loading;
    notifyListeners();
  }

  void setError(String? error) {
    errorMessage = error;
    isLoading = false;
    notifyListeners();
  }
}

class BupryApp extends StatelessWidget {
  const BupryApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Bupry Connector',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF003E7E),
          primary: const Color(0xFF003E7E),
          secondary: const Color(0xFF00E5FF),
        ),
        useMaterial3: true,
      ),
      initialRoute: '/login',
      routes: {
        '/login': (context) => const LoginScreen(),
        '/home': (context) => Consumer<AppState>(
          builder: (context, state, _) => HomeScreen(
            logs: state.logs,
            onRefresh: () async {
              // Lógica de carga será manejada por un controlador o en el widget
            },
            onOpenDrawer: () => Scaffold.of(context).openDrawer(),
          ),
        ),
        '/settings': (context) => const SettingsScreen(),
      },
    );
  }
}

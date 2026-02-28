import 'package:dio/dio.dart';
import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import '../models/log_model.dart';

class ApiService {
  final Dio _dio = Dio();

  Future<List<DataSourceLog>> fetchData(String fullUrl, Map<String, String> headers, int timeout) async {
    try {
      final response = await _dio.get(
        fullUrl,
        options: Options(
          headers: headers..putIfAbsent("Accept", () => "application/json"),
          sendTimeout: Duration(minutes: timeout),
          receiveTimeout: Duration(minutes: timeout),
        ),
      );
      return (response.data as List).map((e) => DataSourceLog.fromJson(e)).toList();
    } on DioException catch (e) {
      if (e.response?.statusCode == 401) throw "401: Token inválido";
      if (e.response?.statusCode == 500) throw "500: Error de servidor";
      throw "Error: ${e.message}";
    }
  }
}

class DbHelper {
  static Future<Database> getDatabase() async {
    return openDatabase(
      join(await getDatabasesPath(), 'bupry.db'),
      onCreate: (db, version) {
        return db.execute("CREATE TABLE config(id INTEGER PRIMARY KEY, urlParts TEXT, headers TEXT, timeout INTEGER)");
      },
      version: 1,
    );
  }
}

class DataSourceLog {
  final String nombre;
  final String estado;
  final String mensaje;
  final String fechaInicio;
  final String configuracion;
  final String usuarioNombre;
  final String usuarioEmail;

  DataSourceLog({
    required this.nombre,
    required this.estado,
    required this.mensaje,
    required this.fechaInicio,
    required this.configuracion,
    required this.usuarioNombre,
    required this.usuarioEmail,
  });

  factory DataSourceLog.fromJson(Map<String, dynamic> json) {
    return DataSourceLog(
      nombre: json['Nombre'] ?? '',
      estado: json['Estado'] ?? '',
      mensaje: json['Mensaje'] ?? '',
      fechaInicio: json['FechaInicio'] ?? '',
      configuracion: json['Configuracion'] ?? '',
      usuarioNombre: json['UsuarioNombre'] ?? '',
      usuarioEmail: json['UsuarioEmail'] ?? '',
    );
  }
}

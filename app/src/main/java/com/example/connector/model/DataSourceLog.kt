package com.example.connector.model

import com.google.gson.annotations.SerializedName

data class DataSourceLog(
    @SerializedName("CantidadColumnas") val cantidadColumnas: Int,
    @SerializedName("CantidadRegistros") val cantidadRegistros: String,
    @SerializedName("Codigo") val codigo: String,
    @SerializedName("Configuracion") val configuracion: String,
    @SerializedName("Estado") val estado: String,
    @SerializedName("FechaInicio") val fechaInicio: String,
    @SerializedName("FechaTermino") val fechaTermino: String,
    @SerializedName("HoraConfiguracion") val horaConfiguracion: String,
    @SerializedName("Id") val id: String,
    @SerializedName("MarcaTiempo") val marcaTiempo: String,
    @SerializedName("Mensaje") val mensaje: String,
    @SerializedName("Nombre") val nombre: String,
    @SerializedName("Posicion") val posicion: String,
    @SerializedName("TiempoEjecucion") val tiempoEjecucion: String,
    @SerializedName("Tipo") val tipo: String,
    @SerializedName("UsuarioEmail") val usuarioEmail: String,
    @SerializedName("UsuarioNombre") val usuarioNombre: String
)

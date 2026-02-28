package com.example.connector.model

import com.google.gson.annotations.SerializedName

data class PerformanceLog(
    @SerializedName("FuenteDatoID") val fuenteDatoId: String,
    @SerializedName("FechaInicio") val fechaInicio: String,
    @SerializedName("TiempoEjecucion") val tiempoEjecucion: String, // Likely a string like "00:00:10" or just seconds
    @SerializedName("CantidadRegistros") val cantidadRegistros: String
)

package com.example.connector.api

import com.example.connector.model.DataSourceLog
import com.example.connector.model.PerformanceLog
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun getDataSourceLastLog(
        @Url url: String,
        @HeaderMap headers: Map<String, String>
    ): List<DataSourceLog>

    @GET
    suspend fun getPerformanceLogs(
        @Url url: String
    ): List<PerformanceLog>
}

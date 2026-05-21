package com.qizhi.pwt.data.repository

import android.content.Context
import com.qizhi.pwt.data.remote.ApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportRepository @Inject constructor(
    private val apiService: ApiService,
    @ApplicationContext private val context: Context
) {
    suspend fun exportData(
        format: String,
        dateFrom: LocalDate,
        dateTo: LocalDate,
        projectId: Long? = null,
        userId: Long? = null
    ): Result<File> {
        return try {
            val response = apiService.exportData(
                format = format,
                dateFrom = dateFrom.toString(),
                dateTo = dateTo.toString(),
                projectId = projectId,
                userId = userId
            )
            if (response.isSuccessful) {
                val body = response.body() ?: return Result.failure(Exception("Empty response"))
                val fileName = "time-entries-$dateFrom-to-$dateTo.$format"
                val file = File(context.cacheDir, fileName)
                file.outputStream().use { output ->
                    body.byteStream().use { input ->
                        input.copyTo(output)
                    }
                }
                Result.success(file)
            } else {
                val errorMsg = when (response.code()) {
                    400 -> "Invalid parameters. Check date range and format."
                    403 -> "You don't have permission to export data."
                    else -> "Export failed (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection lost: ${e.message}"))
        }
    }
}

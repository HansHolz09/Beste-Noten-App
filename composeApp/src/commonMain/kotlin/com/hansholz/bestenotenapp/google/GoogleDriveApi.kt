package com.hansholz.bestenotenapp.google

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.encodeURLPathPart
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

@Serializable
data class GoogleDriveFile(
    val id: String,
    val name: String = "",
    val modifiedTime: String? = null,
)

@Serializable
private data class GoogleDriveFileMetadata(
    val name: String,
    val parents: List<String>,
)

@Serializable
private data class GoogleDriveFileList(
    val files: List<GoogleDriveFile> = emptyList(),
    val nextPageToken: String? = null,
)

class GoogleDriveApi(
    private val httpClient: HttpClient,
    authProvider: GoogleAuthProvider,
) : GoogleApi(authProvider, "Google Drive", 15.seconds) {
    private val baseUrl = "https://www.googleapis.com/drive/v3"
    private val uploadUrl = "https://www.googleapis.com/upload/drive/v3"

    suspend fun createFile(
        name: String,
        json: String,
    ): GoogleDriveFile =
        withTimeout(requestTimeout) {
            val boundary = "beste-noten-app"
            val metadata = Json.encodeToString(GoogleDriveFileMetadata(name, listOf("appDataFolder")))
            val parts = listOf(metadata, json).joinToString("") { "--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$it\r\n" }
            authorizedRequest { forceRefresh ->
                httpClient.post("$uploadUrl/files") {
                    authorize(forceRefresh)
                    parameter("uploadType", "multipart")
                    parameter("fields", "id,name,modifiedTime")
                    setBody(TextContent("$parts--$boundary--", ContentType.MultiPart.Related.withParameter("boundary", boundary)))
                }
            }.orThrow().body()
        }

    suspend fun updateFile(
        id: String,
        json: String,
    ) {
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.patch("$uploadUrl/files/${id.encodeURLPathPart()}") {
                    authorize(forceRefresh)
                    parameter("uploadType", "media")
                    setBody(TextContent(json, ContentType.Application.Json))
                }
            }.orThrow()
        }
    }

    suspend fun listFiles(): List<GoogleDriveFile> {
        val files = mutableListOf<GoogleDriveFile>()
        var pageToken: String? = null
        do {
            val response =
                withTimeout(requestTimeout) {
                    authorizedRequest { forceRefresh ->
                        httpClient.get("$baseUrl/files") {
                            authorize(forceRefresh)
                            header(HttpHeaders.CacheControl, "no-cache, no-store")
                            parameter("spaces", "appDataFolder")
                            parameter("fields", "nextPageToken,files(id,name,modifiedTime)")
                            parameter("pageSize", 1000)
                            pageToken?.let { parameter("pageToken", it) }
                        }
                    }.orThrow().body<GoogleDriveFileList>()
                }
            files += response.files
            pageToken = response.nextPageToken
        } while (pageToken != null)
        return files
    }

    suspend fun readFile(id: String): String =
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.get("$baseUrl/files/${id.encodeURLPathPart()}") {
                    authorize(forceRefresh)
                    header(HttpHeaders.CacheControl, "no-cache, no-store")
                    parameter("alt", "media")
                }
            }.orThrow().bodyAsText()
        }

    suspend fun deleteFile(id: String) {
        withTimeout(requestTimeout) {
            val response =
                authorizedRequest { forceRefresh ->
                    httpClient.delete("$baseUrl/files/${id.encodeURLPathPart()}") {
                        authorize(forceRefresh)
                    }
                }
            if (response.status != HttpStatusCode.NotFound) response.orThrow()
        }
    }
}

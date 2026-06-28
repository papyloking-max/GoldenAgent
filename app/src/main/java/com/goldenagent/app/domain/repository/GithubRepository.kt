package com.goldenagent.app.domain.repository

import java.io.File

interface GithubRepository {
    suspend fun clone(url: String, target: File, token: String?): Result<String>
    suspend fun pull(repoDir: File, token: String?): Result<String>
    suspend fun push(repoDir: File, token: String): Result<String>
    suspend fun commit(repoDir: File, message: String): Result<String>
    suspend fun status(repoDir: File): String
    suspend fun diff(repoDir: File): String
}

package com.goldenagent.app.github

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitService @Inject constructor() {
    data class RepoInfo(val path: String)

    suspend fun clone(url: String, targetDir: File, token: String? = null): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val git = Git.cloneRepository()
                .setURI(url)
                .setDirectory(targetDir)
                .apply { if (!token.isNullOrBlank()) setCredentialsProvider(UsernamePasswordCredentialsProvider(token, "")) }
                .call()
            git.close()
            "Cloned to ${targetDir.absolutePath}"
        }
    }

    suspend fun status(repoDir: File): String = withContext(Dispatchers.IO) {
        Git.open(repoDir).use { git -> git.status().call().toString() }
    }

    suspend fun pull(repoDir: File, token: String? = null): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            Git.open(repoDir).use { git ->
                git.pull()
                    .apply { if (!token.isNullOrBlank()) setCredentialsProvider(UsernamePasswordCredentialsProvider(token, "")) }
                    .call()
                "Pulled"
            }
        }
    }

    suspend fun commit(repoDir: File, message: String, authorName: String = "GoldenAgent", authorEmail: String = "agent@golden.local"): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            Git.open(repoDir).use { git ->
                git.add().addFilepattern(".").call()
                git.commit().setMessage(message).setAuthor(authorName, authorEmail).call()
                "Committed"
            }
        }
    }

    suspend fun push(repoDir: File, token: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            Git.open(repoDir).use { git ->
                git.push().setCredentialsProvider(UsernamePasswordCredentialsProvider(token, "")).call()
                "Pushed"
            }
        }
    }

    suspend fun branches(repoDir: File): List<String> = withContext(Dispatchers.IO) {
        Git.open(repoDir).use { git -> git.branchList().call().map { it.name } }
    }

    suspend fun diff(repoDir: File): String = withContext(Dispatchers.IO) {
        Git.open(repoDir).use { git ->
            val out = java.io.ByteArrayOutputStream()
            git.diff().setOutputStream(out).call()
            out.toString()
        }
    }
}

package com.goldenagent.app.data.repository

import com.goldenagent.app.domain.repository.GithubRepository
import com.goldenagent.app.github.GitService
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GithubRepositoryImpl @Inject constructor(
    private val git: GitService
) : GithubRepository {
    override suspend fun clone(url: String, target: File, token: String?) = git.clone(url, target, token)
    override suspend fun pull(repoDir: File, token: String?) = git.pull(repoDir, token)
    override suspend fun push(repoDir: File, token: String) = git.push(repoDir, token)
    override suspend fun commit(repoDir: File, message: String) = git.commit(repoDir, message)
    override suspend fun status(repoDir: File) = git.status(repoDir)
    override suspend fun diff(repoDir: File) = git.diff(repoDir)
}

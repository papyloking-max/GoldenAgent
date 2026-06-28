package com.goldenagent.app.github

import kotlinx.serialization.Serializable
import retrofit2.http.*

interface GithubApi {
    @GET("search/repositories")
    suspend fun searchRepos(@Query("q") q: String): SearchResult

    @GET("repos/{owner}/{repo}/issues")
    suspend fun issues(@Path("owner") owner: String, @Path("repo") repo: String): List<Issue>

    @POST("repos/{owner}/{repo}/issues")
    suspend fun createIssue(@Path("owner") owner: String, @Path("repo") repo: String, @Body body: IssueCreate): Issue

    @GET("repos/{owner}/{repo}/pulls")
    suspend fun pulls(@Path("owner") owner: String, @Path("repo") repo: String): List<Pull>
}

@Serializable data class SearchResult(val items: List<Repo> = emptyList())
@Serializable data class Repo(val full_name: String, val description: String? = null, val html_url: String)
@Serializable data class Issue(val number: Int, val title: String, val state: String)
@Serializable data class IssueCreate(val title: String, val body: String? = null)
@Serializable data class Pull(val number: Int, val title: String, val state: String)

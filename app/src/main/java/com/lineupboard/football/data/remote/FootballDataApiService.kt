package com.lineupboard.football.data.remote

import com.lineupboard.football.data.remote.dto.MatchesResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for football-data.org API v4.
 *
 * Only the /matches endpoint is used. No odds, bookmaker, prediction or betting
 * endpoints are referenced anywhere. The X-Auth-Token header is added centrally
 * by an OkHttp interceptor (see [FootballDataRepository]).
 */
interface FootballDataApiService {

    @GET("matches")
    suspend fun getMatches(
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
        @Query("competitions") competitions: String? = null
    ): Response<MatchesResponseDto>
}

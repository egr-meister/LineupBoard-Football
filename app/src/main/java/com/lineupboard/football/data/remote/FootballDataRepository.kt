package com.lineupboard.football.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.lineupboard.football.BuildConfig
import com.lineupboard.football.data.DemoData
import com.lineupboard.football.data.remote.dto.MatchDto
import com.lineupboard.football.model.FootballApiResult
import com.lineupboard.football.model.MatchScheduleSettings
import com.lineupboard.football.model.MatchSource
import com.lineupboard.football.model.NormalizedMatch
import com.lineupboard.football.util.AppUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Isolated integration with football-data.org. This is the ONLY place that
 * touches the network. It always returns a stable [FootballApiResult] and never
 * throws into the UI layer.
 */
class FootballDataRepository {

    private val placeholderTokens = setOf("", "your_api_token_here")

    private fun tokenOrNull(): String? {
        val token = BuildConfig.FOOTBALL_DATA_API_TOKEN.trim()
        return if (token.lowercase() in placeholderTokens) null else token
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val service: FootballDataApiService by lazy { buildService() }

    private fun buildService(): FootballDataApiService {
        val token = tokenOrNull()
        // Interceptor adds the auth header only when a real token exists.
        // The token is never logged.
        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
            if (token != null) builder.addHeader("X-Auth-Token", token)
            chain.proceed(builder.build())
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .build()

        val baseUrl = BuildConfig.FOOTBALL_API_BASE_URL.let {
            if (it.endsWith("/")) it else "$it/"
        }
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(FootballDataApiService::class.java)
    }

    /**
     * Fetch matches applying the user's [settings]. Falls back to demo data when
     * no token is configured or demo mode is requested. Returns a friendly error
     * string (never null, never a stack trace) on any failure.
     */
    suspend fun fetchMatches(settings: MatchScheduleSettings): FootballApiResult =
        withContext(Dispatchers.IO) {
            val token = tokenOrNull()

            if (settings.useDemoData || token == null) {
                val msg = if (token == null)
                    "API token is not configured. Showing demo matches."
                else
                    "Demo mode is on. Showing demo matches."
                return@withContext FootballApiResult(
                    ok = true,
                    matches = DemoData.matches,
                    error = msg,
                    usedDemoData = true
                )
            }

            if (!settings.apiEnabled) {
                return@withContext FootballApiResult(
                    ok = true,
                    matches = DemoData.matches,
                    error = "Match Schedule API is turned off in settings. Showing demo matches.",
                    usedDemoData = true
                )
            }

            try {
                val dateFrom = settings.dateFrom.trim().ifBlank { null }
                val dateTo = settings.dateTo.trim().ifBlank { null }
                val comp = settings.competitionCode.trim().ifBlank { null }

                val response = service.getMatches(
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    competitions = comp
                )

                if (!response.isSuccessful) {
                    val friendly = when (response.code()) {
                        403 -> "This data is not available on your current API plan."
                        429 -> "API request limit reached. Please try again later."
                        400 -> "The date range or filter is not supported by the API."
                        in 500..599 -> "The match data service is temporarily unavailable."
                        else -> "Could not load matches (code ${response.code()})."
                    }
                    return@withContext FootballApiResult(false, emptyList(), friendly, false)
                }

                val body = response.body()
                val dtoList = body?.matches ?: emptyList()
                var normalized = dtoList.mapNotNull { normalize(it) }

                // Optional local competition-code filter as a safe extra guard.
                if (comp != null) {
                    val wanted = comp.split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }
                    if (wanted.isNotEmpty()) {
                        normalized = normalized.filter { it.competitionCode.uppercase() in wanted }
                    }
                }

                FootballApiResult(
                    ok = true,
                    matches = normalized,
                    error = "",
                    usedDemoData = false
                )
            } catch (t: Throwable) {
                // Covers no internet (UnknownHostException), timeouts, malformed
                // JSON, etc. The UI decides whether to show cache or demo data.
                val friendly = "Could not reach the match data service. Check your connection and try again."
                FootballApiResult(false, emptyList(), friendly, false)
            }
        }

    private fun normalize(dto: MatchDto?): NormalizedMatch? {
        if (dto == null) return null
        return try {
            val (date, time) = AppUtils.splitUtcDate(dto.utcDate)
            NormalizedMatch(
                id = dto.id?.toString() ?: AppUtils.newId(),
                utcDate = dto.utcDate.orEmpty(),
                date = date,
                time = time,
                competitionName = dto.competition?.name.orEmpty(),
                competitionCode = dto.competition?.code.orEmpty(),
                homeTeam = firstNonBlank(dto.homeTeam?.name, dto.homeTeam?.shortName, "Unknown"),
                awayTeam = firstNonBlank(dto.awayTeam?.name, dto.awayTeam?.shortName, "Unknown"),
                status = dto.status.orEmpty(),
                homeScore = dto.score?.fullTime?.home,
                awayScore = dto.score?.fullTime?.away,
                winner = dto.score?.winner.orEmpty(),
                source = MatchSource.Api
            )
        } catch (t: Throwable) {
            null
        }
    }

    private fun firstNonBlank(vararg values: String?): String =
        values.firstOrNull { !it.isNullOrBlank() } ?: "Unknown"
}

package com.lineupboard.football

import android.app.Application
import com.lineupboard.football.data.LocalRepository
import com.lineupboard.football.data.remote.FootballDataRepository

/**
 * Application-scoped dependency container. Simple manual DI (no Hilt) keeps the
 * project lightweight and stable. Repositories are created lazily and shared.
 */
class LineupApplication : Application() {
    val localRepository: LocalRepository by lazy { LocalRepository(this) }
    val footballRepository: FootballDataRepository by lazy { FootballDataRepository() }
}

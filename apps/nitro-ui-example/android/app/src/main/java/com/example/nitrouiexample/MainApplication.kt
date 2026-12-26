package com.example.nitrouiexample

import android.app.Application
import android.util.Log
import com.margelo.nitro.nitroplayer.core.TrackPlayerCore
import com.margelo.nitro.nitroplayer.core.pause
import com.margelo.nitro.sleeptimer.SleepTimer
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainApplication : Application() {
  private val scope = MainScope()

  override fun onCreate() {
    super.onCreate()
    SleepTimer.addOnEndedListener { late ->
      Log.i("SleepTimer", "Sleep timer ended $late late")
      // The player's service keeps the app running while music plays, so a late timer means nothing was playing at the
      // deadline. Pausing now would stop music the user just started.
      if (late < 10.seconds) scope.launch { TrackPlayerCore.getInstance(this@MainApplication).pause() }
    }
  }
}

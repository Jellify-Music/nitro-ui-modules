package com.margelo.nitro.sleeptimer

import com.margelo.nitroui.runtime.NitroActivity
import com.margelo.nitroui.runtime.NitroActivityInitializer

object SleepTimerModule : NitroActivityInitializer {
  override fun onCreate(activity: NitroActivity) {
    HybridSleepTimer.initialize(activity)
  }
}

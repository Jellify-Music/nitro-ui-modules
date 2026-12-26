package com.margelo.nitro.sleeptimer

import android.app.AlarmManager
import android.os.SystemClock

/** The clock a deadline is measured on. Both keep counting while the device sleeps. */
internal enum class SleepClock(val alarmType: Int) {
  /** Time since boot, which ignores changes to the time of day. */
  ELAPSED(AlarmManager.ELAPSED_REALTIME_WAKEUP) {
    override fun now() = SystemClock.elapsedRealtime()
  },

  /** The time of day, which follows changes to the device's clock. */
  WALL(AlarmManager.RTC_WAKEUP) {
    override fun now() = System.currentTimeMillis()
  };

  abstract fun now(): Long
}

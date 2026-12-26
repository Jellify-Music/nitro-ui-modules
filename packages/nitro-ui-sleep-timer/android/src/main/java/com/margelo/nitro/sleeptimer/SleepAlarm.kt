package com.margelo.nitro.sleeptimer

import android.app.AlarmManager
import android.content.Context
import android.os.Handler
import android.os.Looper

/**
 * Waits for one deadline without polling. Use it on the main thread; it calls back there once.
 *
 * Two one-shot deadlines cover each other, and the first to arrive wins:
 * - A system alarm wakes the device if it is asleep. Before Android 17, Doze can delay it.
 * - A delayed main-thread message isn't affected by Doze, but its clock stops while the CPU sleeps. A playing media
 *   service keeps the CPU awake, so this is the one that ends music on time in Doze.
 */
internal class SleepAlarm(
  context: Context,
  private val clock: SleepClock,
  private val deadline: Long,
  onEnd: () -> Unit,
) {
  private val alarmManager = context.getSystemService(AlarmManager::class.java)
  private val handler = Handler(Looper.getMainLooper())
  private var onEnd: (() -> Unit)? = onEnd
  private val listener = AlarmManager.OnAlarmListener { check() }
  private val message = Runnable { check() }

  val millisecondsRemaining: Long
    get() = deadline - clock.now()

  fun start() {
    alarmManager.setOneShot(clock.alarmType, deadline, TAG, listener, handler)
    handler.postDelayed(message, millisecondsRemaining)
  }

  fun cancel() {
    onEnd = null
    alarmManager.cancel(listener)
    handler.removeCallbacks(message)
  }

  private fun check() {
    val callback = onEnd ?: return
    if (millisecondsRemaining > 0) {
      // The device's clock moved back after the message was posted.
      cancel()
      onEnd = callback
      start()
      return
    }
    cancel()
    callback()
  }

  private companion object {
    const val TAG = "nitro-ui-sleep-timer"
  }
}

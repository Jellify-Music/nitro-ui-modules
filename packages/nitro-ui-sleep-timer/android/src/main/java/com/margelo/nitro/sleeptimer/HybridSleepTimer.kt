package com.margelo.nitro.sleeptimer

import android.content.Context
import com.margelo.nitro.core.Callback
import com.margelo.nitro.core.ErrorSource
import com.margelo.nitro.core.RuntimeResources
import com.margelo.nitro.core.callOnUI
import java.lang.ref.WeakReference
import kotlin.math.ceil

class HybridSleepTimer : HybridSleepTimerSpec(), AutoCloseable {
  init {
    RuntimeResources.register(this)
  }

  private var alarm: SleepAlarm? = null

  override val endTimestamp: Double?
    get() = alarm?.let { (System.currentTimeMillis() + it.millisecondsRemaining).toDouble() }

  override fun startAfter(milliseconds: Double, onEnd: Callback<() -> Unit>) {
    require(milliseconds > 0 && milliseconds <= MAXIMUM_MILLISECONDS) {
      "Expected a positive, finite number of milliseconds, but received $milliseconds."
    }
    val clock = SleepClock.ELAPSED
    start(clock, clock.now() + ceil(milliseconds).toLong(), onEnd)
  }

  override fun startAt(timestamp: Double, onEnd: Callback<() -> Unit>) {
    val clock = SleepClock.WALL
    require(timestamp > clock.now() && timestamp <= MAXIMUM_MILLISECONDS) {
      "Expected a timestamp in the future, but received $timestamp."
    }
    start(clock, ceil(timestamp).toLong(), onEnd)
  }

  override fun cancel() {
    alarm?.cancel()
    alarm = null
  }

  override fun close() = dispose()

  override fun dispose() {
    RuntimeResources.unregister(this)
    cancel()
    super.dispose()
  }

  private fun start(clock: SleepClock, deadline: Long, onEnd: Callback<() -> Unit>) {
    cancel()
    // The system holds the alarm, so it must not keep this object alive.
    val owner = WeakReference(this)
    val next =
      SleepAlarm(context, clock, deadline) {
        val timer = owner.get()
        if (timer != null) {
          // Clear the alarm first, because the callback may start another one.
          timer.alarm = null
          onEnd.callOnUI(source = ErrorSource.TIMER)
        }
      }
    alarm = next
    next.start()
  }

  companion object : HybridSleepTimerSpec.Companion {
    // The latest time a JavaScript Date can hold. Far larger values would overflow the native clocks.
    private const val MAXIMUM_MILLISECONDS = 8.64e15

    private lateinit var context: Context

    internal fun initialize(context: Context) {
      this.context = context.applicationContext
    }

    override fun constructor() = HybridSleepTimer()
  }
}

package com.margelo.nitro.sleeptimer

import android.content.Context
import com.margelo.nitro.core.Callback
import com.margelo.nitro.core.ErrorSource
import com.margelo.nitro.core.RuntimeResources
import com.margelo.nitro.core.callOnUI
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

/** The JavaScript API of [SleepTimer]. Closing the JavaScript runtime removes its listeners, not the timer. */
class HybridSleepTimer : HybridSleepTimerSpec(), AutoCloseable {
  init {
    RuntimeResources.register(this)
  }

  private val removers = mutableSetOf<() -> Unit>()

  override val endTimestamp: Double?
    get() = SleepTimer.endTime?.toEpochMilli()?.toDouble()

  override fun startAfter(milliseconds: Double) = SleepTimer.startAfter(context, milliseconds.milliseconds)

  override fun startAt(timestamp: Double) {
    require(timestamp.isFinite()) { "Expected a finite timestamp, but received $timestamp." }
    SleepTimer.startAt(context, Instant.ofEpochMilli(timestamp.toLong()))
  }

  override fun cancel() = SleepTimer.cancel()

  override fun addOnEndedListener(listener: Callback<(Double) -> Unit>): ListenerSubscription {
    val remove =
      SleepTimer.addOnEndedListener { late ->
        listener.callOnUI(late.toDouble(DurationUnit.MILLISECONDS), source = ErrorSource.TIMER)
      }
    removers.add(remove)
    return ListenerSubscription(
      Callback.native {
        removers.remove(remove)
        remove()
      }
    )
  }

  override fun close() = dispose()

  override fun dispose() {
    RuntimeResources.unregister(this)
    for (remove in removers) remove()
    removers.clear()
    super.dispose()
  }

  companion object : HybridSleepTimerSpec.Companion {
    private lateinit var context: Context

    internal fun initialize(context: Context) {
      this.context = context.applicationContext
    }

    override fun constructor() = HybridSleepTimer()
  }
}

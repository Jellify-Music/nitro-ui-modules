package com.margelo.nitro.sleeptimer

import android.content.Context
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * The app's sleep timer, shared with JavaScript. Use it on the main thread. It works whether or not JavaScript is
 * running.
 *
 * The operating system holds the deadline, so nothing runs while the timer waits. The timer belongs to the process: a
 * playing media service keeps the process alive, so the timer still ends after the user swipes the app away.
 */
object SleepTimer {
  // The latest time a JavaScript Date can hold. Far larger values would overflow the native clocks.
  private const val MAXIMUM_MILLISECONDS = 8_640_000_000_000_000L

  private var alarm: SleepAlarm? = null
  private val listeners = linkedMapOf<Int, (Duration) -> Unit>()
  private var nextListenerId = 0

  /** When the running timer ends, or `null` when none is running. */
  val endTime: Instant?
    get() = alarm?.let { Instant.now().plusMillis(it.millisecondsRemaining) }

  /**
   * Starts a timer that ends after [duration], replacing the running one. Changing the device's clock doesn't change
   * how long it takes.
   */
  fun startAfter(context: Context, duration: Duration) {
    require(duration.isPositive() && duration <= MAXIMUM_MILLISECONDS.milliseconds) {
      "Expected a positive, finite duration, but received $duration."
    }
    val clock = SleepClock.ELAPSED
    // A duration below a millisecond still waits.
    start(context, clock, clock.now() + duration.inWholeMilliseconds.coerceAtLeast(1))
  }

  /** Starts a timer that ends at [time], replacing the running one. It follows the device's clock when that changes. */
  fun startAt(context: Context, time: Instant) {
    require(time.isAfter(Instant.now()) && time <= Instant.ofEpochMilli(MAXIMUM_MILLISECONDS)) {
      "Expected a time in the future, but received $time."
    }
    start(context, SleepClock.WALL, time.toEpochMilli())
  }

  /** Cancels the running timer without calling the listeners. Does nothing when none is running. */
  fun cancel() {
    alarm?.cancel()
    alarm = null
  }

  /**
   * Calls [listener] each time a timer ends, in the order they were added. It receives how late the timer is, which is
   * long when the system had frozen the app at the deadline. Call the returned function to remove the listener.
   *
   * Add listeners in `Application.onCreate`, which runs once per process.
   */
  fun addOnEndedListener(listener: (late: Duration) -> Unit): () -> Unit {
    val id = nextListenerId++
    listeners[id] = listener
    return { listeners.remove(id) }
  }

  private fun start(context: Context, clock: SleepClock, deadline: Long) {
    cancel()
    val next = SleepAlarm(context.applicationContext, clock, deadline) { end((clock.now() - deadline).milliseconds) }
    alarm = next
    next.start()
  }

  private fun end(late: Duration) {
    // Clear the alarm first, because a listener may start another one.
    alarm = null
    // A listener may also remove itself while it runs.
    for (listener in listeners.values.toList()) listener(late)
  }
}

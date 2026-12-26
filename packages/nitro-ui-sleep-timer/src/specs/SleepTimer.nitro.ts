import { Android, iOS, type HybridObject } from 'nitro-core'
import type { ListenerSubscription } from './ListenerSubscription'

export * from '#nitro/SleepTimer'

/**
 * Ends once at a chosen time, such as to pause music.
 *
 * The app has one timer, and native code owns it. The operating system holds the deadline, so nothing runs while it
 * waits. The timer keeps running when JavaScript stops, and JavaScript that starts later sees the running timer.
 */
@Android({
  language: 'kotlin',
  implementation: { className: 'HybridSleepTimer' },
})
@iOS({
  language: 'swift',
  implementation: { className: 'HybridSleepTimer' },
})
export declare class SleepTimer extends HybridObject {
  public constructor()

  /** When the running timer ends, in milliseconds since 1970 like `Date.now()`, or `undefined` when none is running. */
  readonly endTimestamp: number | undefined

  /**
   * Starts a timer that ends after a number of milliseconds, replacing the running one.
   * Changing the device's clock doesn't change how long it takes.
   * Throws when `milliseconds` isn't a positive, finite number.
   */
  startAfter(milliseconds: number): void

  /**
   * Starts a timer that ends at a time, replacing the running one. Pass a date as `date.getTime()`.
   * It follows the device's clock when that changes.
   * Throws when `timestamp` isn't in the future.
   */
  startAt(timestamp: number): void

  /** Cancels the running timer without calling the listeners. Does nothing when none is running. */
  cancel(): void

  /**
   * Calls the listener when a timer ends, while JavaScript is running. Work that must always happen, such as pausing
   * music, belongs in a Swift or Kotlin listener.
   *
   * `millisecondsLate` is large when the system had suspended the app at the deadline.
   */
  addOnEndedListener(listener: (millisecondsLate: number) => void): ListenerSubscription
}

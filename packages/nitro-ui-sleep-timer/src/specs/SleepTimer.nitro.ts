import { Android, iOS, type HybridObject } from 'nitro-core'

export * from '#nitro/SleepTimer'

/**
 * Calls back once at a chosen time, such as to pause music.
 *
 * The operating system holds the deadline, so nothing runs while the timer waits.
 * Keep a reference to the timer: it is canceled when JavaScript garbage-collects it.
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
  startAfter(milliseconds: number, onEnd: () => void): void

  /**
   * Starts a timer that ends at a time, replacing the running one. Pass a date as `date.getTime()`.
   * It follows the device's clock when that changes.
   * Throws when `timestamp` isn't in the future.
   */
  startAt(timestamp: number, onEnd: () => void): void

  /** Cancels the running timer without calling back. Does nothing when no timer is running. */
  cancel(): void
}

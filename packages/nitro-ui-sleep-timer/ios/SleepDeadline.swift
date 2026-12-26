internal import Foundation

/// When a sleep timer ends.
enum SleepDeadline {
  /// A point on the clock that keeps counting while the device sleeps and ignores changes to the time of day.
  case elapsed(ContinuousClock.Instant)
  /// A time of day, which follows changes to the device's clock.
  case date(Date)

  var secondsRemaining: Double {
    switch self {
    case .elapsed(let instant): return ContinuousClock.now.duration(to: instant) / .seconds(1)
    case .date(let date): return date.timeIntervalSinceNow
    }
  }

  var date: Date {
    switch self {
    case .elapsed: return Date(timeIntervalSinceNow: secondsRemaining)
    case .date(let date): return date
    }
  }
}

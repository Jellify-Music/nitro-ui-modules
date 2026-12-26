public import Foundation
internal import NitroModules

/// The app's sleep timer, shared with JavaScript. It works whether or not JavaScript is running.
///
/// The operating system holds the deadline, so nothing runs while the timer waits.
@MainActor
public final class SleepTimer {
  /// `secondsLate` is large when iOS had suspended the app at the deadline.
  public typealias EndedListener = @MainActor (_ secondsLate: TimeInterval) -> Void

  public static let shared = SleepTimer()

  // The latest time a JavaScript Date can hold. Far larger values would overflow the native clocks.
  private static let maximumSeconds = 8.64e12

  // Releasing the alarm cancels it.
  private var alarm: SleepAlarm?
  private var listeners: [(id: Int, listener: EndedListener)] = []
  private var nextListenerId = 0

  private init() {}

  /// When the running timer ends, or `nil` when none is running.
  public var endDate: Date? {
    return alarm?.deadline.date
  }

  /// Starts a timer that ends after a number of seconds, replacing the running one.
  /// Changing the device's clock doesn't change how long it takes.
  public func start(after seconds: TimeInterval) throws {
    guard seconds > 0, seconds <= Self.maximumSeconds else {
      throw RuntimeError("Expected a positive, finite duration, but received \(seconds) seconds.")
    }
    start(deadline: .elapsed(.now + .seconds(seconds)))
  }

  /// Starts a timer that ends at a date, replacing the running one. It follows the device's clock when that changes.
  public func start(at date: Date) throws {
    guard date.timeIntervalSinceNow > 0, date.timeIntervalSince1970 <= Self.maximumSeconds else {
      throw RuntimeError("Expected a time in the future, but received \(date.timeIntervalSince1970) seconds since 1970.")
    }
    start(deadline: .date(date))
  }

  /// Cancels the running timer without calling the listeners. Does nothing when none is running.
  public func cancel() {
    alarm = nil
  }

  /// Calls the listener each time a timer ends, in the order they were added.
  /// Call the returned function to remove the listener.
  @discardableResult
  public func addOnEndedListener(_ listener: @escaping EndedListener) -> @MainActor () -> Void {
    let id = nextListenerId
    nextListenerId += 1
    listeners.append((id: id, listener: listener))
    return { [weak self] in self?.listeners.removeAll { $0.id == id } }
  }

  private func start(deadline: SleepDeadline) {
    alarm = SleepAlarm(deadline: deadline) { [weak self] in
      MainActor.assumeIsolated { self?.end(secondsLate: max(-deadline.secondsRemaining, 0)) }
    }
  }

  private func end(secondsLate: TimeInterval) {
    // Clear the alarm first, because a listener may start another one.
    alarm = nil
    // A listener may also remove itself while it runs.
    let current = listeners
    for (_, listener) in current {
      listener(secondsLate)
    }
  }
}

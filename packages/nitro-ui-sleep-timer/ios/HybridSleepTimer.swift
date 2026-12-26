internal import Foundation
internal import NitroModules
internal import NitroModulesCxx
internal import NitroUIErrorReporting

final class HybridSleepTimer: HybridSleepTimerSpec {
  // The latest time a JavaScript Date can hold. Far larger values would overflow the native clocks.
  private static let maximumMilliseconds = 8.64e15

  // Releasing the alarm cancels it.
  private var alarm: SleepAlarm?

  var endTimestamp: Double? {
    return alarm.map { $0.deadline.date.timeIntervalSince1970 * 1_000 }
  }

  func startAfter(milliseconds: Double, onEnd: any Callback<(), Void>) throws {
    guard milliseconds > 0, milliseconds <= Self.maximumMilliseconds else {
      throw RuntimeError("Expected a positive, finite number of milliseconds, but received \(milliseconds).")
    }
    start(deadline: .elapsed(.now + .seconds(milliseconds / 1_000)), onEnd: onEnd)
  }

  func startAt(timestamp: Double, onEnd: any Callback<(), Void>) throws {
    let date = Date(timeIntervalSince1970: timestamp / 1_000)
    guard timestamp <= Self.maximumMilliseconds, date.timeIntervalSinceNow > 0 else {
      throw RuntimeError("Expected a timestamp in the future, but received \(timestamp).")
    }
    start(deadline: .date(date), onEnd: onEnd)
  }

  func cancel() throws {
    alarm = nil
  }

  func dispose() {
    alarm = nil
  }

  private func start(deadline: SleepDeadline, onEnd: any Callback<(), Void>) {
    alarm = SleepAlarm(deadline: deadline) { [weak self] in
      // Clear the alarm first, because the callback may start another one.
      self?.alarm = nil
      do {
        try onEnd.callSync()
      } catch {
        UncaughtErrorReporter.report(.timer, error)
      }
    }
  }
}

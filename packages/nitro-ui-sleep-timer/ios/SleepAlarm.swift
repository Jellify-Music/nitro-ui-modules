internal import Dispatch
internal import Foundation
internal import UIKit

/// Waits for one deadline without polling. Create it on the main thread; it calls back there once.
///
/// The kernel holds a single one-shot timer. If iOS suspends the app, the timer can't fire until the app
/// resumes, so returning to the foreground checks the deadline again.
final class SleepAlarm {
  let deadline: SleepDeadline
  private let timer: any DispatchSourceTimer
  private var observers: [any NSObjectProtocol] = []
  private var onEnd: (() -> Void)?

  init(deadline: SleepDeadline, onEnd: @escaping () -> Void) {
    self.deadline = deadline
    self.onEnd = onEnd
    timer = DispatchSource.makeTimerSource(queue: .main)
    timer.setEventHandler { [weak self] in self?.check() }
    schedule()
    timer.activate()
    let names = [UIApplication.willEnterForegroundNotification, .NSSystemClockDidChange]
    observers = names.map { name in
      NotificationCenter.default.addObserver(forName: name, object: nil, queue: .main) { [weak self] _ in
        self?.check()
      }
    }
  }

  // Deinit can run on Hermes' finalizer thread. Both calls are safe from any thread.
  deinit {
    timer.cancel()
    for observer in observers {
      NotificationCenter.default.removeObserver(observer)
    }
  }

  private func check() {
    guard let onEnd else { return }
    // The system may fire early, and the clock may have changed since the timer was scheduled.
    guard deadline.secondsRemaining <= 0 else {
      schedule()
      return
    }
    self.onEnd = nil
    onEnd()
  }

  private func schedule() {
    let remaining = max(deadline.secondsRemaining, 0)
    // The leeway lets iOS combine this wake-up with others, which saves power.
    timer.schedule(wallDeadline: .now() + remaining, repeating: .never, leeway: .seconds(1))
  }
}

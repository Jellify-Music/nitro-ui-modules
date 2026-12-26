internal import Foundation
internal import NitroModules
internal import NitroModulesCxx
internal import NitroUIErrorReporting

/// The JavaScript API of ``SleepTimer``. JavaScript calls it on the main thread.
final class HybridSleepTimer: HybridSleepTimerSpec {
  // This object owns the callbacks, so they are released with the JavaScript runtime while the timer keeps running.
  private var callbacks: [(id: Int, callback: any Callback<Double, Void>)] = []
  private var nextCallbackId = 0
  private var removeEndedListener: (@MainActor () -> Void)?

  var endTimestamp: Double? {
    return MainActor.assumeIsolated {
      SleepTimer.shared.endDate.map { $0.timeIntervalSince1970 * 1_000 }
    }
  }

  func startAfter(milliseconds: Double) throws {
    try MainActor.assumeIsolated { try SleepTimer.shared.start(after: milliseconds / 1_000) }
  }

  func startAt(timestamp: Double) throws {
    let date = Date(timeIntervalSince1970: timestamp / 1_000)
    try MainActor.assumeIsolated { try SleepTimer.shared.start(at: date) }
  }

  func cancel() throws {
    MainActor.assumeIsolated { SleepTimer.shared.cancel() }
  }

  func addOnEndedListener(listener: any Callback<Double, Void>) throws -> ListenerSubscription {
    if removeEndedListener == nil {
      removeEndedListener = MainActor.assumeIsolated {
        SleepTimer.shared.addOnEndedListener { [weak self] in self?.emitEnded(secondsLate: $0) }
      }
    }
    let id = nextCallbackId
    nextCallbackId += 1
    callbacks.append((id: id, callback: listener))
    return ListenerSubscription(remove: .native { [weak self] in
      self?.callbacks.removeAll { $0.id == id }
    })
  }

  // Deinit can run on Hermes' finalizer thread.
  deinit {
    guard let removeEndedListener else { return }
    DispatchQueue.main.async { removeEndedListener() }
  }

  private func emitEnded(secondsLate: TimeInterval) {
    let current = callbacks
    for (_, callback) in current {
      do {
        try callback.callSync(secondsLate * 1_000)
      } catch {
        UncaughtErrorReporter.report(.timer, error)
      }
    }
  }
}

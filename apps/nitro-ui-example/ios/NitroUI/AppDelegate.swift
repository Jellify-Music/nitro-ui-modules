import NitroPlayer
import NitroSleepTimer
import NitroUIApp
import NitroUIDev
import NitroUIRuntime
import UIKit

@main
final class AppDelegate: NitroUIAppDelegate {
  override var runtimeModules: [RuntimeModule] {
    return .app + .installed
  }

  override func application(
    _ application: UIApplication,
    didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
  ) -> Bool {
    registerDevLoader()
    SleepTimer.shared.addOnEndedListener { secondsLate in
      NSLog("Sleep timer ended %.3f seconds late", secondsLate)
      // iOS keeps the app running while music plays, so a late timer means nothing was playing at the deadline.
      // Pausing now would stop music the user just started.
      guard secondsLate < 10 else { return }
      // nitro-ui-player has no public Swift API yet, so patches/ adds this one.
      NativeTrackPlayer.pause()
    }
    return super.application(application, didFinishLaunchingWithOptions: launchOptions)
  }
}

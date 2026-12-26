# nitro-ui-sleep-timer

A sleep timer for [NitroUI](https://nitro-ui.com), with Swift, Kotlin and JavaScript APIs. It ends once, after a duration or at a set time, and calls your code. The typical use is to pause music.

- **No polling.** The operating system holds the deadline. Nothing ticks while the timer waits.
- **Works without JavaScript.** The app has one timer, and native code owns it. Start it from JavaScript, and your Swift or Kotlin listener still runs after JavaScript has stopped.

## Install

```sh
bun add nitro-ui-sleep-timer
```

Then rebuild the native app.

On Android 12 and 13, exact alarms need a permission. Without it, the timer can end up to 10 minutes late while the phone sleeps with no audio playing. Add it to your app's `AndroidManifest.xml`. The user isn't asked, and later Android versions don't need it.

```xml
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" android:maxSdkVersion="33" />
```

## Pause music when the timer ends

Add a native listener when the app launches. It runs in the background, whether or not JavaScript is running.

On iOS, in `AppDelegate.swift`:

```swift
import NitroSleepTimer

// In application(_:didFinishLaunchingWithOptions:)
SleepTimer.shared.addOnEndedListener { secondsLate in
  guard secondsLate < 10 else { return }
  player.pause()
}
```

On Android, in your `Application` class. Set its name as `android:name` on `<application>` in the manifest.

```kotlin
import com.margelo.nitro.sleeptimer.SleepTimer

class MainApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    SleepTimer.addOnEndedListener { late ->
      if (late < 10.seconds) player.pause()
    }
  }
}
```

Check how late the timer is before you pause. If the user pauses the music early, the system can suspend the app past the deadline. The timer then ends when the app wakes up, which can be the moment the user presses play again. A playing app isn't suspended, so a late timer means nothing was playing at the deadline.

The [example app](../../apps/nitro-ui-example) does this with `nitro-ui-player`.

## Start and cancel the timer

All three APIs control the same timer. Starting it again replaces the running one. Call the Swift and Kotlin APIs on the main thread.

```ts
import { SleepTimer } from 'nitro-ui-sleep-timer'

SleepTimer.startAfter(30 * 60_000) // in 30 minutes

const date = new Date(2027, 11, 23, 22, 0)
SleepTimer.startAt(date.getTime()) // at a set time

SleepTimer.endTimestamp // when it ends, or undefined
SleepTimer.cancel()

// Updates the UI. It runs only while JavaScript does.
const subscription = SleepTimer.addOnEndedListener((millisecondsLate) => {})
subscription.remove()
```

```swift
try SleepTimer.shared.start(after: 30 * 60)
try SleepTimer.shared.start(at: date)
SleepTimer.shared.endDate
SleepTimer.shared.cancel()
```

```kotlin
SleepTimer.startAfter(context, 30.minutes)
SleepTimer.startAt(context, instant)
SleepTimer.endTime
SleepTimer.cancel()
```

## When native listeners run

| Your app | iOS | Android |
| --- | --- | --- |
| Open, or playing audio in the background | On time, within about a second | On time |
| Swiped away while audio plays | Never, because iOS ends the app and its audio | On time, if a media service keeps playing |
| In the background without audio | Late, when the app next wakes up | On time, or late if the system froze the app |
| Ended by the system | Never | Never |

Playing audio in the background needs the `audio` background mode on iOS and a `mediaPlayback` foreground service on Android. No iOS API runs an app's code at an exact time while the app is suspended. To reach the user days later, schedule a notification instead.

## How it works

- **iOS:** one `DispatchSourceTimer` with a second of leeway, so iOS can combine the wake-up with others. It checks the deadline again when the app returns to the foreground or the clock changes.
- **Android:** one exact `AlarmManager` alarm, plus one delayed main-thread message. Before Android 17, Doze can delay the alarm. The message isn't delayed while a playing media service keeps the CPU awake. The first to arrive cancels the other.

# nitro-ui-sleep-timer

A sleep timer for [NitroUI](https://nitro-ui.com). It calls back once, after a duration or at a set time, so a music app can pause its player.

The operating system holds the deadline. Nothing polls or ticks while the timer waits.

## Install

```sh
bun add nitro-ui-sleep-timer
```

Then rebuild the native app.

On Android 12 and 13, exact alarms need a permission. Without it, the timer can end up to 10 minutes late while the phone sleeps with no audio playing. Add it to your app's `AndroidManifest.xml`. The user isn't asked, and later Android versions don't need it.

```xml
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" android:maxSdkVersion="33" />
```

## Use

```ts
import { SleepTimer } from 'nitro-ui-sleep-timer'

// Keep the timer outside your components. It is canceled when it is garbage-collected.
const sleepTimer = new SleepTimer()

// In 30 minutes
sleepTimer.startAfter(30 * 60_000, () => player.pause())

// At a set time
const date = new Date(2027, 11, 23, 22, 0)
sleepTimer.startAt(date.getTime(), () => player.pause())

sleepTimer.endTimestamp // when it ends, or undefined
sleepTimer.cancel()
```

Each `SleepTimer` runs one timer. Starting it again replaces the running one.

## When the callback runs

The callback is JavaScript, so your app's process has to be alive to run it.

| Your app | iOS | Android |
| --- | --- | --- |
| Open, or playing audio in the background | On time, within about a second | On time |
| In the background without audio | When the user returns, because iOS suspends the app | On time, or when the system next lets the app run |
| Closed or killed by the system | Never | Never |

For music, the app needs the `audio` background mode on iOS and a `mediaPlayback` foreground service on Android. Your player normally sets these up. No iOS API runs an app's code at an exact time while the app is suspended. If you need to reach the user days later, schedule a notification instead.

On Android, NitroUI stops JavaScript when its Activity is destroyed, for example when the user swipes the app away. The timer doesn't call back after that, even if a media service keeps playing.

## How it works

- **iOS:** one `DispatchSourceTimer` with a second of leeway, so iOS can combine the wake-up with others. It checks the deadline again when the app returns to the foreground or the clock changes.
- **Android:** one exact `AlarmManager` alarm, plus one delayed main-thread message. Before Android 17, Doze can delay the alarm. The message isn't delayed while a playing media service keeps the CPU awake. The first to arrive cancels the other.

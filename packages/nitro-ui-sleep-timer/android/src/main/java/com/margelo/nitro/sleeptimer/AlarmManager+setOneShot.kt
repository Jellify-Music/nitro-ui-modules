package com.margelo.nitro.sleeptimer

import android.app.AlarmManager
import android.os.Build
import android.os.Handler
import java.util.concurrent.Executor

private const val ANDROID_17 = 37
private const val INEXACT_WINDOW_MILLISECONDS = 10 * 60 * 1000L

/** Sets the most precise alarm this device allows. None of them asks the user for a permission. */
internal fun AlarmManager.setOneShot(
  type: Int,
  triggerAt: Long,
  tag: String,
  listener: AlarmManager.OnAlarmListener,
  handler: Handler,
) {
  if (Build.VERSION.SDK_INT >= ANDROID_17 && setExactWhileIdle(type, triggerAt, tag, listener, handler)) return
  try {
    setExact(type, triggerAt, tag, listener, handler)
  } catch (_: SecurityException) {
    // Android 12 and 13 need SCHEDULE_EXACT_ALARM here. The app may not declare it, or the user may have revoked it.
    setWindow(type, triggerAt, INEXACT_WINDOW_MILLISECONDS, tag, listener, handler)
  }
}

/** Sets an alarm that Doze doesn't delay. Returns false when the device doesn't allow it. */
private fun AlarmManager.setExactWhileIdle(
  type: Int,
  triggerAt: Long,
  tag: String,
  listener: AlarmManager.OnAlarmListener,
  handler: Handler,
): Boolean {
  // TODO: Call this overload directly once NitroUI compiles against SDK 37. It compiles against 36 today.
  return try {
    val method =
      AlarmManager::class.java.getMethod(
        "setExactAndAllowWhileIdle",
        Int::class.javaPrimitiveType,
        Long::class.javaPrimitiveType,
        String::class.java,
        Executor::class.java,
        AlarmManager.OnAlarmListener::class.java,
      )
    val executor = Executor { command -> handler.post(command) }
    method.invoke(this, type, triggerAt, tag, executor, listener)
    true
  } catch (_: ReflectiveOperationException) {
    false
  }
}

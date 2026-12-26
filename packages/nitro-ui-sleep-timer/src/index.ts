import { SleepTimer as SleepTimerClass } from './specs/SleepTimer.nitro'

/** The app's sleep timer, shared with Swift and Kotlin. */
export const SleepTimer = new SleepTimerClass()
export type { ListenerSubscription } from './specs/ListenerSubscription'

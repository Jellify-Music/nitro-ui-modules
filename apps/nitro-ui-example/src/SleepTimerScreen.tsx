import { useCallback, useState } from 'react'
import { Text, useColorScheme, View } from 'nitro-ui-renderer'
import { SleepTimer } from 'nitro-ui-sleep-timer'
import { Button } from './Button'

const MINUTE = 60_000
const durations = [
  { label: '10 seconds', milliseconds: 10_000 },
  { label: '30 minutes', milliseconds: 30 * MINUTE },
  { label: '1 hour', milliseconds: 60 * MINUTE },
  { label: '2 hours', milliseconds: 120 * MINUTE },
]

// The timer is canceled when it is garbage-collected, so keep it outside the component.
const sleepTimer = new SleepTimer()

function describeRunningTimer(): string {
  const timestamp = sleepTimer.endTimestamp
  if (timestamp === undefined) return 'No timer is running.'
  const date = new Date(timestamp)
  return `Ends ${date.toLocaleString()}`
}

function tomorrowMorning(): Date {
  const date = new Date()
  date.setDate(date.getDate() + 1)
  date.setHours(7, 0, 0, 0)
  return date
}

export function SleepTimerScreen() {
  const colorScheme = useColorScheme()
  const [status, setStatus] = useState(describeRunningTimer)

  const onEnd = useCallback(() => {
    const date = new Date()
    // A music app would pause its player here.
    setStatus(`Ended ${date.toLocaleString()}`)
  }, [])
  const startTomorrow = useCallback(() => {
    const date = tomorrowMorning()
    sleepTimer.startAt(date.getTime(), onEnd)
    setStatus(describeRunningTimer())
  }, [onEnd])
  const cancel = useCallback(() => {
    sleepTimer.cancel()
    setStatus(describeRunningTimer())
  }, [])

  return (
    <View layout={{ flex: 1, justifyContent: 'center', paddingHorizontal: 24 }}>
      <Text fontSize={28} fontWeight="bold" color={colorScheme === 'dark' ? 'white' : 'black'}>Sleep timer</Text>
      <Text color={0x808080ff} layout={{ marginTop: 8, marginBottom: 12 }}>{status}</Text>
      {durations.map(({ label, milliseconds }) => (
        <Button
          key={label}
          label={label}
          onPress={() => {
            sleepTimer.startAfter(milliseconds, onEnd)
            setStatus(describeRunningTimer())
          }}
        />
      ))}
      <Button label="Tomorrow at 7:00" onPress={startTomorrow} />
      <Button label="Cancel" onPress={cancel} />
    </View>
  )
}

import { useCallback, useEffect, useState } from 'react'
import { useNowPlaying } from 'nitro-ui-player'
import { Text, useColorScheme, View } from 'nitro-ui-renderer'
import { SleepTimer } from 'nitro-ui-sleep-timer'
import { Button } from './Button'
import { playMusic } from './playMusic'

const MINUTE = 60_000
const durations = [
  { label: '20 seconds', milliseconds: 20_000 },
  { label: '30 minutes', milliseconds: 30 * MINUTE },
  { label: '1 hour', milliseconds: 60 * MINUTE },
  { label: '2 hours', milliseconds: 120 * MINUTE },
]

function describeTimer(): string {
  const timestamp = SleepTimer.endTimestamp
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
  const player = useNowPlaying()
  const [status, setStatus] = useState(describeTimer)

  // This only updates the screen. The music is paused natively, in AppDelegate.swift and MainApplication.kt.
  useEffect(() => {
    const subscription = SleepTimer.addOnEndedListener((millisecondsLate) => {
      console.log(`JS sleep timer ended ${millisecondsLate} ms late`)
      const date = new Date()
      setStatus(`Ended ${date.toLocaleString()}`)
    })
    return () => subscription.remove()
  }, [])

  const play = useCallback(() => {
    playMusic().catch(console.error)
  }, [])
  const startTomorrow = useCallback(() => {
    const date = tomorrowMorning()
    SleepTimer.startAt(date.getTime())
    setStatus(describeTimer())
  }, [])
  const cancel = useCallback(() => {
    SleepTimer.cancel()
    setStatus(describeTimer())
  }, [])

  return (
    <View layout={{ flex: 1, justifyContent: 'center', paddingHorizontal: 24 }}>
      <Text fontSize={28} fontWeight="bold" color={colorScheme === 'dark' ? 'white' : 'black'}>Sleep timer</Text>
      <Text color={0x808080ff} layout={{ marginTop: 8 }}>{`Music: ${player.currentState}`}</Text>
      <Text color={0x808080ff} layout={{ marginTop: 4, marginBottom: 12 }}>{status}</Text>
      <Button label="Play music" onPress={play} />
      {durations.map(({ label, milliseconds }) => (
        <Button
          key={label}
          label={label}
          onPress={() => {
            SleepTimer.startAfter(milliseconds)
            setStatus(describeTimer())
          }}
        />
      ))}
      <Button label="Tomorrow at 7:00" onPress={startTomorrow} />
      <Button label="Cancel" onPress={cancel} />
    </View>
  )
}

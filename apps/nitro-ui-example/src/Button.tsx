import { useMemo } from 'react'
import { TapGestureRecognizer, Text, useColorScheme, View } from 'nitro-ui-renderer'

export interface ButtonProps {
  label: string
  onPress: () => void
}

export function Button({ label, onPress }: ButtonProps) {
  const colorScheme = useColorScheme()
  const gestures = useMemo(() => {
    const tap = new TapGestureRecognizer()
    tap.onTap = onPress
    return [tap]
  }, [onPress])
  return (
    <View
      style={{ cornerRadius: 12, background: 'rgba(120, 120, 128, 0.16)' }}
      layout={{ marginTop: 12, paddingVertical: 14, paddingHorizontal: 20, alignItems: 'center' }}
      gestureRecognizers={gestures}
    >
      <Text color={colorScheme === 'dark' ? 'white' : 'black'}>{label}</Text>
    </View>
  )
}

import { PlayerQueue, TrackPlayer, type TrackItem } from 'nitro-ui-player'

const track: TrackItem = {
  id: 'soundhelix-1',
  title: 'SoundHelix Song 1',
  artist: 'T. Schürger',
  album: 'SoundHelix',
  duration: 372,
  url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3',
  artwork: null,
}

let isLoaded = false

export async function playMusic(): Promise<void> {
  if (isLoaded === false) {
    await TrackPlayer.configure({ showInNotification: true })
    const playlistId = await PlayerQueue.createPlaylist('Sleep timer example')
    await PlayerQueue.addTracksToPlaylist(playlistId, [track])
    await PlayerQueue.loadPlaylist(playlistId, 0)
    isLoaded = true
  }
  await TrackPlayer.play()
}

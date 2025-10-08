package com.example.musicsensor.screens

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.musicsensor.musicData.Music
import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.compose.runtime.*
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class MusicViewModel : ViewModel() {
    var audioList by mutableStateOf<List<Music>>(emptyList())
        private set
    var currentSong by  mutableStateOf<Music?>(null)
    private var currentIndex = 0
    fun loadAudioFiles(context: Context) {
        val musicList = mutableListOf<Music>()
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE)
        val selection = MediaStore.Audio.Media.IS_MUSIC + " != 0"
        val cursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,  // Remove selection filter
            null,
            MediaStore.Audio.Media.DATE_ADDED + " DESC" // Sort by recent files
        )

        cursor?.use {
            val idColumn = it.getColumnIndex(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndex(MediaStore.Audio.Media.TITLE)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn)
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                musicList.add(Music(id, title, uri))
            }
        }
        audioList = musicList
    }


    fun playSong(song: Music, exoPlayer: ExoPlayer) {
        exoPlayer.setMediaItem(MediaItem.fromUri(song.uri))
        exoPlayer.prepare()
        exoPlayer.play()
        currentIndex = audioList.indexOf(song)
        currentSong = song
    }

    fun playNextSong(exoPlayer: ExoPlayer) {
        if (audioList.isNotEmpty()) {
            currentIndex = (currentIndex + 1) % audioList.size
            playSong(audioList[currentIndex], exoPlayer)
        }
    }

    fun playPreviousSong(exoPlayer: ExoPlayer) {
        if (audioList.isNotEmpty()) {
            currentIndex = if (currentIndex - 1 < 0) audioList.size - 1 else currentIndex - 1
            playSong(audioList[currentIndex], exoPlayer)
        }
    }
}
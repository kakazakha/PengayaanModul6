package com.zakha.miniplayer

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment

class PlayerFragment : Fragment() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrent: TextView
    private lateinit var tvDurasi: TextView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_player, container, false)

        seekBar = view.findViewById(R.id.seekBar)
        tvCurrent = view.findViewById(R.id.tvCurrent)
        tvDurasi = view.findViewById(R.id.tvDurasi)

        // Inisialisasi MediaPlayer
        try {
            mediaPlayer = MediaPlayer.create(context, R.raw.music_sample)
            setupSeekBar()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        view.findViewById<Button>(R.id.btnPlay).setOnClickListener {
            mediaPlayer?.start()
            updateSeekBar()
        }

        view.findViewById<Button>(R.id.btnPause).setOnClickListener {
            mediaPlayer?.pause()
        }

        view.findViewById<Button>(R.id.btnStop).setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.prepare() // Reset ke posisi awal
            mediaPlayer?.seekTo(0)
            seekBar.progress = 0
        }

        return view
    }

    private fun setupSeekBar() {
        mediaPlayer?.let {
            seekBar.max = it.duration
            tvDurasi.text = formatTime(it.duration)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) mediaPlayer?.seekTo(progress)
                tvCurrent.text = formatTime(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun updateSeekBar() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                seekBar.progress = it.currentPosition
                handler.postDelayed({ updateSeekBar() }, 1000)
            }
        }
    }

    private fun formatTime(milliseconds: Int): String {
        val minutes = (milliseconds / 1000) / 60
        val seconds = (milliseconds / 1000) % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mediaPlayer?.release()
        mediaPlayer = null
        handler.removeCallbacksAndMessages(null)
    }
}

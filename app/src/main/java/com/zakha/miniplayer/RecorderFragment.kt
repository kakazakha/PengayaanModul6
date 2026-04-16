package com.zakha.miniplayer

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.io.File
import java.io.IOException

class RecorderFragment : Fragment() {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var isRecording = false
    private lateinit var outputFile: String
    private val REQUEST_MIC = 200

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_recorder, container, false)

        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
        val btnRekam = view.findViewById<Button>(R.id.btnRekam)
        val btnPutar = view.findViewById<Button>(R.id.btnPutar)

        outputFile = "${requireContext().externalCacheDir?.absolutePath}/rekaman.mp4"

        btnRekam.setOnClickListener {
            if (checkPermission()) {
                if (!isRecording) {
                    startRecording()
                    tvStatus.text = "Sedang merekam..."
                    btnRekam.text = "Stop Rekam"
                } else {
                    stopRecording()
                    tvStatus.text = "Rekaman selesai. Tekan Putar untuk mendengarkan."
                    btnRekam.text = "Mulai Rekam"
                }
            } else {
                requestPermission()
            }
        }

        btnPutar.setOnClickListener {
            if (File(outputFile).exists()) {
                playRecording()
            } else {
                Toast.makeText(context, "Belum ada rekaman.", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(Manifest.permission.RECORD_AUDIO),
            REQUEST_MIC
        )
    }

    private fun startRecording() {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(outputFile)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(128000)

            try {
                prepare()
                start()
                isRecording = true
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        recorder?.apply {
            try {
                stop()
            } catch (e: RuntimeException) {
            }
            release()
        }
        recorder = null
        isRecording = false
    }

    private fun playRecording() {
        player?.release()
        player = MediaPlayer().apply {
            try {
                setDataSource(outputFile)
                prepare()
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recorder?.release()
        player?.release()
        recorder = null
        player = null
    }
}

package com.test.mynative

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hj.opuscode.utils.OpusPlayTask
import com.hj.opuscode.utils.OpusRecorderTask
import java.io.File

class OpusTestActivity : AppCompatActivity(), View.OnClickListener, OpusPlayTask.OnOpusPlayListener{
    private val TAG = javaClass.simpleName

    private lateinit var recorderBtn: Button
    private lateinit var playBtn: Button
    private lateinit var playPcmBtn: Button


    private var recorderFilePath: String = ""
    private var recorderPcmFilePath: String = ""
    private var recorderDecodedPcmFilePath: String = ""

    private var opusPlayTask: OpusPlayTask? = null
    private var opusRecorderTask: OpusRecorderTask? = null
    private lateinit var audioManager: AudioManager

    private val permissionRequestCode = 10

    private val sampleRate = 16000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_opus_text)
        val APP_RECORDER_FILE_PATH: String = getExternalFilesDir(null).toString() + File.separator + "opusaudiodemo" + File.separator
        recorderFilePath = APP_RECORDER_FILE_PATH + "opusVoice_1782973126960.ops"
        recorderPcmFilePath = APP_RECORDER_FILE_PATH + "recorder.pcm"
        recorderDecodedPcmFilePath = APP_RECORDER_FILE_PATH + "recorderDecoded.pcm"//解码后的PCM文件
        audioManager = getSystemService(AudioManager::class.java)
        initView()
        initData()
    }

    private fun initData() {
        recorderBtn.setOnClickListener(this)
        playBtn.setOnClickListener(this)
        playPcmBtn.setOnClickListener(this)
    }

    private fun initView() {
        recorderBtn = findViewById(R.id.recorder_btn)
        playBtn = findViewById(R.id.play_btn)
        playPcmBtn = findViewById(R.id.play_pcm_btn)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.recorder_btn -> {
                if (opusRecorderTask == null) {
                    startRecorder()
                } else {
                    stopRecorder()
                }
            }
            R.id.play_btn -> {
                if (opusPlayTask == null) {
                    startPlay()
                } else {
                    stopPlay()
                }
            }
            R.id.play_pcm_btn -> {
                if (opusPlayTask == null) {
                    startPcmPlay()
                } else {
                    stopPlay()
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            permissionRequestCode -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startRecorder()
                } else {
                    toast(getString(R.string.permission_denied))
                }
            }
        }
    }

    private fun startRecorder() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED) {
            toast(getString(R.string.record_permission_denied))
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), permissionRequestCode)
            return
        }
        if (opusRecorderTask != null) {
            toast(getString(R.string.play_error))
            return
        }
        recorderBtn.setText(R.string.stop_record)
        playPcmBtn.isEnabled = false
        playBtn.isEnabled = false

        opusRecorderTask = OpusRecorderTask(recorderFilePath, recorderPcmFilePath, sampleRate)
        Thread(opusRecorderTask).start()
    }

    private fun stopRecorder() {
        recorderBtn.setText(R.string.start_record)
        playPcmBtn.isEnabled = true
        playBtn.isEnabled = true
        if (opusRecorderTask != null) {
            opusRecorderTask!!.stop()
            opusRecorderTask = null
        }
    }

    private fun startPlay() {
        if (!File(recorderFilePath).exists() || opusPlayTask != null) {
            toast(getString(R.string.play_opus_error))
            return
        }
        recorderBtn.isEnabled = false
        playPcmBtn.isEnabled = false
        playBtn.setText(R.string.stop_opus)
        opusPlayTask = OpusPlayTask(audioManager, recorderFilePath, recorderDecodedPcmFilePath)
        opusPlayTask!!.onOpusPlayListener = this
        Thread(opusPlayTask).start()
    }

    private fun startPcmPlay() {
        if (!File(recorderDecodedPcmFilePath).exists() || opusPlayTask != null) {
            toast(getString(R.string.play_pcm_error))
            return
        }
        recorderBtn.isEnabled = false
        playBtn.isEnabled = false
        playPcmBtn.setText(R.string.stop_pcm)
        opusPlayTask = OpusPlayTask(audioManager, recorderDecodedPcmFilePath, null, true, sampleRate)
        opusPlayTask!!.onOpusPlayListener = this
        Thread(opusPlayTask).start()
    }

    private fun stopPlay() {
        playBtn.setText(R.string.play_opus_and_save_pcm)
        playPcmBtn.setText(R.string.play_pcm)
        playPcmBtn.isEnabled = true
        playBtn.isEnabled = true
        recorderBtn.isEnabled = true
        if (opusPlayTask != null) {
            opusPlayTask!!.stop()
            opusPlayTask = null
        }
    }

    override fun onCompere() {
        runOnUiThread {
            playBtn.setText(R.string.play_opus_and_save_pcm)
            playPcmBtn.setText(R.string.play_pcm)
            playPcmBtn.isEnabled = true
            playBtn.isEnabled = true
            recorderBtn.isEnabled = true
        }
        if (opusPlayTask != null) {
            opusPlayTask = null
        }
    }

    fun log(msg: String) {
        Log.d(TAG, msg)
    }

    private var toast: Toast? = null
    private fun toast(msg: String) {
        if (toast != null) {
            toast!!.cancel()
            toast = null
        }
        toast = Toast.makeText(this, msg, Toast.LENGTH_LONG)
        toast!!.show()
    }
}
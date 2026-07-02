package com.test.mynative

import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.test.mynative.databinding.ActivityMainBinding
import com.test.utils.AudioTrackPlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val handle = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            if (msg.what == 100) {
                val path = msg.data.getString("path")
                play(path!!)
            }
        }
    }

    private val REQUEST_PERMISSION_CODE = 1000
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        checkPermission()
        // Example of a call to a native method
//        binding.sampleText.text = stringFromJNI()
        binding.sampleText.setOnClickListener {
            val path = this@MainActivity.getExternalFilesDir(null)
//            GlobalScope.launch(Dispatchers.IO) {
////                if (SilkCodec.isPlaying()) {
////                    Log.i("MainActivity", "已暂停")
////                    SilkCodec.stopPlay()
////                    return@launch
////                }
////                SilkCodec.playSilk("$path/voice/1202672129_s.silk") {
////                    Log.i("MainActivity", "$it")
////                }
////                SilkCodec.playSilk("$path/voice/test33.silk") {
////                    Log.i("MainActivity", "$it")
////                }
//                AudioTrackPlay.playSilk("$path/voice/test33.silk") {
//                    Log.i("MainActivity", "$it")
//                }
//            }

            val msg = Message.obtain()
            msg.what = 100
            msg.data.putString("path", "$path/voice/1016922409_s.silk")
            if (handle.hasMessages(100)) {
                handle.removeMessages(100)
            }
            handle.sendMessageDelayed(msg, 500)

        }
        binding.sampleText2.setOnClickListener {
            val path = this@MainActivity.getExternalFilesDir(null)

            val msg = Message.obtain()
            msg.what = 100
            msg.data.putString("path", "$path/voice/1273807270_s.silk")
            if (handle.hasMessages(100)) {
                handle.removeMessages(100)
            }
            handle.sendMessageDelayed(msg, 500)
//            AudioTrackMgr.startFilePlay("$path/voice/test.pcm")
        }
    }

    private fun play(path: String) {
        // 获取 AudioManager
        val audioManager = this@MainActivity.getSystemService(AUDIO_SERVICE) as AudioManager


// 设置媒体音量
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),  // 最大音量
            0 // flags
        )
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_RAISE, // 增大音量
            0
        );
        GlobalScope.launch(Dispatchers.IO) {
            try {
//                AudioTrackPlay.stopPlay()

                AudioTrackPlay.playSilk(path) {
                    Log.i("MainActivity", "$it")
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "err0 ", e)
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.M)
    private fun checkPermission() {
        val permissions = packageManager.getPackageInfo(
            packageName,
            PackageManager.GET_PERMISSIONS
        ).requestedPermissions
        permissions.forEach {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (ContextCompat.checkSelfPermission(this, it)
                    == PackageManager.PERMISSION_DENIED
                ) {
                    requestPermissions(
                        arrayOf(it),
                        REQUEST_PERMISSION_CODE
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val uri = Uri.parse("package:com.test.mynative")
                    try {
                        startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uri)
                        )
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }

    /**
     * A native method that is implemented by the 'mynative' native library,
     * which is packaged with this application.
     */
//    external fun stringFromJNI(): String

    companion object {
        // Used to load the 'mynative' library on application startup.
        init {

        }
    }
}
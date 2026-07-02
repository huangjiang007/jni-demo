package com.test.mynative

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
//import com.blankj.utilcode.util.FileUtils
//import com.wakeup.common.log.LogUtils
import java.io.FileInputStream

/**
 * @Author:  zgh
 * @CreateDate:  2025/5/24 9:41
 * @Description: 类功能描述说明
 */
object AudioTrackMgr {

    private const val TAG = "AudioTrackMgr"
    private var mAudioTrack: AudioTrack? = null
    private val streamType = AudioManager.STREAM_MUSIC // 音频流类型
    private val sampleRateInHz = 44100 // 采样率
    private val channelConfig = AudioFormat.CHANNEL_OUT_MONO // 声道配置
    private var audioFormat = AudioFormat.ENCODING_PCM_16BIT // 音频格式
    private val bufferSizeInBytes =
        AudioTrack.getMinBufferSize(sampleRateInHz, channelConfig, audioFormat) // 缓冲区大小
    private var mListener: OnAudioPlayListener? = null

    private val PLAY_START_STATE = 0
    private val PLAY_ERROR_STATE = 1
    private val PLAY_COMPLETE_STATE = 2
    private val PLAY_ING_STATE = 3

    // 监听播放完成状态的计时器
    private val mHandler by lazy { Handler(Looper.getMainLooper()) }

    fun startPlayTts(dataArray: ByteArray?) {
        mAudioTrack?.release()
        if (dataArray == null || dataArray.isEmpty()) {
            stopAudioTrack()
            return
        }
        try {
            initAudioTrack(AudioFormat.ENCODING_PCM_16BIT)
            val writeResult = mAudioTrack?.write(dataArray, 0, dataArray.size)
            if (writeResult == AudioTrack.ERROR_INVALID_OPERATION
                || writeResult == AudioTrack.ERROR_BAD_VALUE
            ) {
//                LogUtils.d(TAG, "writeResult error = $writeResult")
                stopAudioTrack()
            }
        } catch (e: Exception) {
//            LogUtils.e(TAG, "write audioTrack error = ${e.message}")
            mListener?.onPlayState(PLAY_ERROR_STATE)
            stopAudioTrack()
        }
    }

    fun startPlayTts(dataArray: FloatArray?) {
        if (dataArray == null || dataArray.isEmpty()) {
            stopAudioTrack()
            return
        }
        try {
            initAudioTrack(AudioFormat.ENCODING_PCM_FLOAT)
            val writeResult =
                mAudioTrack?.write(dataArray, 0, dataArray.size, AudioTrack.WRITE_BLOCKING)
            if (writeResult == AudioTrack.ERROR_INVALID_OPERATION
                || writeResult == AudioTrack.ERROR_BAD_VALUE
            ) {
//                LogUtils.d(TAG, "writeResult error = $writeResult")
                stopAudioTrack()
            }
        } catch (e: Exception) {
//            LogUtils.e(TAG, "write audioTrack error = ${e.message}")
            mListener?.onPlayState(PLAY_ERROR_STATE)
            stopAudioTrack()
        }
    }

    fun startFilePlay(audioFile: String?) {
//        if (!FileUtils.isFile(audioFile)) {
//            stopAudioTrack()
//            return
//        }
        var inputStream: FileInputStream? = null
        val buffer = ByteArray(2048)
        var isPlayIng = false
        try {
            initAudioTrack(AudioFormat.ENCODING_PCM_16BIT)
            inputStream = FileInputStream(audioFile)
            var read: Int
            while (inputStream.read(buffer).also { read = it } > 0) {
                mAudioTrack?.write(buffer, 0, read)
                if (!isPlayIng) {
                    isPlayIng = true
                    mListener?.onPlayState(PLAY_ING_STATE)
                }
            }
            stopAudioTrack()
        } catch (e: Exception) {
            mListener?.onPlayState(PLAY_ERROR_STATE)
//            LogUtils.d(TAG, "startFilePlay", e)
            stopAudioTrack()
        }
    }

    private fun initAudioTrack(audioFormat: Int) {
        if (mAudioTrack != null) return
        this.audioFormat = audioFormat
        mAudioTrack = AudioTrack(
            streamType,
            sampleRateInHz,
            channelConfig,
            audioFormat,
            bufferSizeInBytes,
            AudioTrack.MODE_STREAM
        )
        mAudioTrack?.play()
        mListener?.onPlayState(PLAY_START_STATE)
        listenerOnComplete()
    }

    fun registerListener(listener: OnAudioPlayListener) {
        mListener = listener
    }

    fun stopAudioTrack() {
        if (mAudioTrack == null) return
        try {
            mAudioTrack?.release()
            mListener?.onPlayState(PLAY_COMPLETE_STATE)
        } catch (e: Exception) {
//            LogUtils.e(TAG, "stopAudioTrack error ${e.message}")
            mListener?.onPlayState(PLAY_ERROR_STATE)
        } finally {
            mAudioTrack = null
            mListener = null
            mHandler.removeCallbacksAndMessages(null)
        }
    }

    private fun listenerOnComplete() {
        mHandler.postDelayed({
            if (mAudioTrack?.playState != AudioTrack.PLAYSTATE_STOPPED) {
                listenerOnComplete()
            } else {
                stopAudioTrack()
            }
        }, 500)
    }

    fun isPlaying() = mAudioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING

    interface OnAudioPlayListener {
        fun onPlayState(sate: Int)
    }
}
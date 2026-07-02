package com.test.utils

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import com.hj.silkdecode.SilkCodec
import java.io.DataInputStream
import java.io.EOFException
import java.io.File
import java.io.FileInputStream
import java.lang.Short
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.ByteArray
import kotlin.Double
import kotlin.Exception
import kotlin.Float
import kotlin.Int
import kotlin.ShortArray
import kotlin.String
import kotlin.byteArrayOf
import kotlin.math.max
import kotlin.math.min
import kotlin.math.tanh


object AudioTrackPlay {

    // silk的文件魔数
    val HEADER: ByteArray = byteArrayOf(0x02, 0x23, 0x21, 0x53, 0x49, 0x4c, 0x4b, 0x5f, 0x56, 0x33)
    var mAudioTrack: AudioTrack? = null
    val mBufferSizeInBytes: Int = AudioTrack.getMinBufferSize(
        44100,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )


    // 使用
    fun playSilk(path: String, listener: SilkCodec.OnSilkPlayListener) {
        mAudioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,
            44100,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            mBufferSizeInBytes,
            AudioTrack.MODE_STREAM
        )
        val file = File(path)
        val dis: DataInputStream?
        try {
            dis = DataInputStream(FileInputStream(file))
            val head = ByteArray(10)
            dis.read(head)
            if (!head.contentEquals(HEADER)) {
                Log.e("SilkCodec", "playSilk  不是silk文件")
                listener.onPlayState(SilkCodec.PLAY_ERROR_STATE)
                return
            }

            // 这里添加实际的音频处理代码
            val data = ByteArray(1024)
            val outBuffer = ShortArray(1024 * 8)
            SilkCodec.initDecoder(44100)
            mAudioTrack?.setVolume(1.0f)
            mAudioTrack?.play()
            listener.onPlayState(SilkCodec.PLAY_START_STATE)
            var isPlayIng = false
            while (true) {
                val size = Short.reverseBytes(dis.readShort())
                if (size <= 0) break
                var ret = dis.read(data, 0, size.toInt())
                if (ret != size.toInt()) break
                ret = SilkCodec.decode2(data, size, outBuffer)
                if (ret <= 0) break
                if (mAudioTrack == null) break // 外部停止播放
                val audioData = amplifyPCMDataWithSoftClipping(shortsToBytesWithBuffer(outBuffer), 2f)
                mAudioTrack?.write(audioData, 0, ret)
                if (!isPlayIng) {
                    isPlayIng = true
                    listener.onPlayState(SilkCodec.PLAY_ING_STATE)
                }
            }
            dis.close()
        } catch (e: EOFException) {
            listener.onPlayState(SilkCodec.PLAY_ERROR_STATE)
            Log.e("SilkCodec", "playSilk  e: " + e.message)
        } catch (e: Exception) {
            listener.onPlayState(SilkCodec.PLAY_ERROR_STATE)
            Log.e("SilkCodec", "playSilk  e: " + e.message)
        }

        // 清理资源
        if (mAudioTrack != null) {
            mAudioTrack?.stop()
            mAudioTrack?.release()
            mAudioTrack = null
        }
        SilkCodec.destroyDecoder()
    }

    // 更高效的单行写法
    fun shortsToBytesWithBuffer(shorts: ShortArray): ByteArray {
        val buffer = ByteBuffer.allocate(shorts.size * 2)
            .order(ByteOrder.LITTLE_ENDIAN)
        buffer.asShortBuffer().put(shorts)
        return buffer.array()
    }


    // 读取 PCM 数据并放大
    private fun amplifyPCMData(pcmData: ByteArray, volumeFactor: Float): ByteArray {
        val amplifiedData = ByteArray(pcmData.size)

            // 16-bit PCM 数据
            var i = 0
            while (i < pcmData.size) {
                // 将两个字节组合成 short
                val sample =
                    ((pcmData[i + 1].toInt() shl 8) or (pcmData[i].toInt() and 0xFF)).toShort()


                // 应用音量因子
                var amplifiedSample = (sample * volumeFactor).toInt()


                // 限制在 16-bit 范围内
                if (amplifiedSample > kotlin.Short.Companion.MAX_VALUE) {
                    amplifiedSample = kotlin.Short.Companion.MAX_VALUE.toInt()
                } else if (amplifiedSample < kotlin.Short.Companion.MIN_VALUE) {
                    amplifiedSample = kotlin.Short.Companion.MIN_VALUE.toInt()
                }


                // 写回字节数组
                amplifiedData[i] = (amplifiedSample and 0xFF).toByte()
                amplifiedData[i + 1] = ((amplifiedSample shr 8) and 0xFF).toByte()
                i += 2
            }

        return amplifiedData
    }

    private fun amplifyPCMDataWithSoftClipping(pcmData: ByteArray, volumeFactor: Float): ByteArray {
        val amplifiedData = ByteArray(pcmData.size)

            // 16-bit PCM 数据
            var i = 0
            while (i < pcmData.size) {
                // 将两个字节组合成 short
                val sample =
                    ((pcmData[i + 1].toInt() shl 8) or (pcmData[i].toInt() and 0xFF)).toShort()


                // 应用音量因子
                var amplifiedSample = (sample * volumeFactor).toDouble()


                // 软削波：使用双曲正切函数将幅度限制在[-32767, 32767]之间
                // 注意：双曲正切函数的输入需要归一化，输出也需要还原
                val normalized = amplifiedSample / 32768.0
                val clipped: Double = tanh(normalized)
                amplifiedSample = clipped * 32768.0


                // 转换为整数
                val intSample = Math.round(amplifiedSample).toInt()


                // 写回字节数组
                amplifiedData[i] = (intSample and 0xFF).toByte()
                amplifiedData[i + 1] = ((intSample shr 8) and 0xFF).toByte()
                i += 2
            }

        return amplifiedData
    }

    fun stopPlay() {
        if (mAudioTrack != null) {
            mAudioTrack?.stop()
            mAudioTrack?.release()
            mAudioTrack = null
        }
    }


}
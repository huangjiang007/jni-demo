package com.hj.silkdecode;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.audiofx.AudioEffect;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SilkCodec {
    private static AudioTrack mAudioTrack = null;
    private static int mBufferSizeInBytes = AudioTrack.getMinBufferSize(44100, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);

    public static final int PLAY_START_STATE = 0; // 播放开始
    public static final int PLAY_ERROR_STATE = -1; // 播放错误
    public static final int PLAY_ING_STATE = 1; // 播放中
    public static final int PLAY_COMPLETE_STATE = 2; // 播放完成

    // silk的文件魔数
    public static final byte[] HEADER = {0x02, 0x23, 0x21, 0x53, 0x49, 0x4c, 0x4b, 0x5f, 0x56, 0x33};

    static {
        System.loadLibrary("silkDecode");
    }

    // 初始化编码器
    public static native int initEncoder(int sampleRate, int bitRate);

    // 初始化解码器
    public static native int initDecoder(int sampleRate);

    // 编码音频数据
    public static native byte[] encode(short[] input);

    // 解码音频数据
    public static native short[] decode(byte[] input);

    // 解码音频数据
    public static native int decode2(byte[] input, short size, short[] output);

    // 销毁编码器
    public static native void destroyEncoder();

    // 销毁解码器
    public static native void destroyDecoder();


    // 使用
    public static void playSilk(String path, OnSilkPlayListener listener) {
        mAudioTrack = new AudioTrack(AudioManager.STREAM_MUSIC, 44100, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, mBufferSizeInBytes, AudioTrack.MODE_STREAM);
        File file = new File(path);
        DataInputStream dis;
        try {
            dis = new DataInputStream(new FileInputStream(file));
            byte[] head = new byte[10];
            dis.read(head);
            if (!Arrays.equals(head, HEADER)) {
                Log.e("SilkCodec", "playSilk  不是silk文件");
                listener.onPlayState(PLAY_ERROR_STATE);
                return;
            }

            // 这里添加实际的音频处理代码
            byte[] data = new byte[1024];
            short[] outBuffer = new short[1024 * 8];
            initDecoder(44100);
            mAudioTrack.setVolume(2);
            mAudioTrack.play();
            listener.onPlayState(PLAY_START_STATE);
            boolean isPlayIng = false;
            while (true) {
                short size = Short.reverseBytes(dis.readShort());
                if (size <= 0) break;
                int ret = dis.read(data, 0, size);
                if (ret != size) break;
                ret = decode2(data, size, outBuffer);
                if (ret <= 0) break;
                if (mAudioTrack == null) break; // 外部停止播放
                mAudioTrack.write(outBuffer, 0, ret);
                if (!isPlayIng) {
                    isPlayIng = true;
                    listener.onPlayState(PLAY_ING_STATE);
                }
            }
            dis.close();
        } catch (EOFException e) {
            listener.onPlayState(PLAY_ERROR_STATE);
            Log.e("SilkCodec", "playSilk  e: " + e.getMessage());
        } catch (Exception e) {
            listener.onPlayState(PLAY_ERROR_STATE);
            Log.e("SilkCodec", "playSilk  e: " + e.getMessage());
        }

        // 清理资源
        if (mAudioTrack != null) {
            mAudioTrack.stop();
            mAudioTrack.release();
            mAudioTrack = null;
        }
        destroyDecoder();
    }

    // 使用示例
    public void main2(String path, String outPath) {
//        SilkCodec codec = new SilkCodec();

        // 初始化编解码器（16kHz采样率，20kbps比特率）
//        initEncoder(16000, 20000);
        File file = new File(path);
        DataOutputStream out = null;
        DataInputStream dis = null;
        try {
            dis = new DataInputStream(new FileInputStream(file));
            out = new DataOutputStream(new FileOutputStream(outPath));
            byte[] head = new byte[10];
            dis.read(head);
            if (!Arrays.equals(head, HEADER)) return;


            // 这里添加实际的音频处理代码
            byte[] data = new byte[1024];
            short[] outBuffer = new short[1024 * 8];
            List<short[]> list = new ArrayList<>();
            initDecoder(44100);
            while (true) {
                short size = Short.reverseBytes(dis.readShort());
                if (size <= 0) break;
                int ret = dis.read(data, 0, size);
                if (ret != size) break;
                short[] result = decode(data);
                for (short s : result) {
                    out.writeShort(s);
                }
//                list.add(result);
//                if (ret <= 0) break;
//                mAudioTrack.write(outBuffer, 0, ret);
//                AudioTrackMgr.INSTANCE.startPlayTts(outBuffer);
            }
            // ...
            out.close();
            dis.close();
        } catch (FileNotFoundException e) {

            System.err.println("Failed to FileNotFoundException e: ");
        } catch (IOException e) {
            System.err.println("Failed to IOException e: ");
        }

//        int ret = codec.initDecoder(16000);
//        if (ret != 0) {
//            System.err.println("Failed to initialize decoder: " + ret);
//            return;
//        }

        // 清理资源
        destroyEncoder();
        destroyDecoder();
    }

    public static boolean isPlaying() {
        if (mAudioTrack == null) return false;
        return mAudioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
    }

    public static void stopPlay() {
        if (mAudioTrack != null) {
            mAudioTrack.stop();
            mAudioTrack.release();
            mAudioTrack = null;
        }
    }

    public interface OnSilkPlayListener {
        void onPlayState(int state);
    }
}
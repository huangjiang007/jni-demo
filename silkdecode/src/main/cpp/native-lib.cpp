#include <jni.h>
#include <string>
#include "interface/SKP_Silk_SDK_API.h"
#include "interface/SKP_Silk_control.h"
#include "interface/SKP_Silk_typedef.h"
#include "interface/SKP_Silk_errors.h"

// 全局变量用于存储编解码器状态
static void *encoder_state = nullptr;
static void *decoder_state = nullptr;
static SKP_SILK_SDK_EncControlStruct enc_control;
static SKP_SILK_SDK_DecControlStruct dec_control;

extern "C" {

JNIEXPORT jint JNICALL
Java_com_hj_silkdecode_SilkCodec_initEncoder(
        JNIEnv *env,
        jobject /* this */,
        jint sample_rate,
        jint bit_rate) {
    (void)env;

    SKP_int32 enc_size_bytes;
    SKP_int ret;

    // 获取编码器大小
    ret = SKP_Silk_SDK_Get_Encoder_Size(&enc_size_bytes);
    if (ret) return ret;

    // 分配内存
    encoder_state = malloc(enc_size_bytes);
    if (encoder_state == nullptr) return -1;

    // 初始化编码器
    ret = SKP_Silk_SDK_InitEncoder(encoder_state, &enc_control);
    if (ret) return ret;

    // 设置编码参数
    enc_control.API_sampleRate = sample_rate;
    enc_control.maxInternalSampleRate = sample_rate;
    enc_control.packetSize = (sample_rate * 20) / 1000; // 20ms帧
    enc_control.bitRate = bit_rate;
    enc_control.packetLossPercentage = 0;
    enc_control.complexity = 2;
    enc_control.useInBandFEC = 0;
    enc_control.useDTX = 0;

    return 0;
}

JNIEXPORT jint JNICALL
Java_com_hj_silkdecode_SilkCodec_initDecoder(
        JNIEnv *env,
        jobject /* this */,
        jint sample_rate) {
    (void)env;

    SKP_int32 dec_size_bytes;
    SKP_int ret;

    // 获取解码器大小
    ret = SKP_Silk_SDK_Get_Decoder_Size(&dec_size_bytes);
    if (ret) return ret;

    // 分配内存
    decoder_state = malloc(dec_size_bytes);
    if (decoder_state == nullptr) return -1;

    // 初始化解码器
    ret = SKP_Silk_SDK_InitDecoder(decoder_state);
    if (ret) return ret;

    // 设置解码参数
    dec_control.API_sampleRate = sample_rate;
//    dec_control.API_sampleRate = 44100;

    return 0;
}

JNIEXPORT jbyteArray JNICALL
Java_com_hj_silkdecode_SilkCodec_encode(
        JNIEnv *env,
        jobject /* this */,
        jshortArray input) {

    jsize input_len = env->GetArrayLength(input);
    jshort *input_buf = env->GetShortArrayElements(input, nullptr);

    // 预估输出大小（每个样本最大1字节）
    SKP_int16 max_bytes = input_len;
    SKP_uint8 *output_buf = new SKP_uint8[max_bytes];
    SKP_int16 nBytes = max_bytes;

    // 编码
    SKP_int ret = SKP_Silk_SDK_Encode(encoder_state, &enc_control,
                                      input_buf, input_len, output_buf, &nBytes);

    env->ReleaseShortArrayElements(input, input_buf, JNI_ABORT);

    if (ret) {
        delete[] output_buf;
        return nullptr;
    }

    // 创建输出字节数组
    jbyteArray output = env->NewByteArray(nBytes);
    env->SetByteArrayRegion(output, 0, nBytes, (jbyte *) output_buf);

    delete[] output_buf;
    return output;
}

JNIEXPORT jshortArray JNICALL
Java_com_hj_silkdecode_SilkCodec_decode(
        JNIEnv *env,
        jobject /* this */,
        jbyteArray input) {
    if (decoder_state == nullptr) return nullptr;

    jsize input_len = env->GetArrayLength(input);
    jbyte *input_buf = env->GetByteArrayElements(input, nullptr);

    // 预估输出大小（20ms音频）
    SKP_int16 max_samples = (dec_control.API_sampleRate * 20) / 1000;
    SKP_int16 *output_buf = new SKP_int16[max_samples];
    SKP_int16 out_samples;

    // 解码
    SKP_int ret = SKP_Silk_SDK_Decode(decoder_state, &dec_control,
                                      0, (SKP_uint8 *) input_buf, input_len, output_buf,
                                      &out_samples);

    env->ReleaseByteArrayElements(input, input_buf, JNI_ABORT);

    if (ret) {
        delete[] output_buf;
        return nullptr;
    }

    // 创建输出短整型数组
    jshortArray output = env->NewShortArray(out_samples);
    env->SetShortArrayRegion(output, 0, out_samples, output_buf);

    delete[] output_buf;
    return output;
}


JNIEXPORT jint JNICALL
Java_com_hj_silkdecode_SilkCodec_decode2(
        JNIEnv *env,
        jobject /* this */,
        jbyteArray input_, jshort byteSize, jshortArray output_) {
    if (decoder_state == nullptr) return 0;

    jbyte *input_buf = env->GetByteArrayElements(input_, 0);
    jshort *output_buf = env->GetShortArrayElements(output_, 0);

    // 预估输出大小（20ms音频）
    SKP_int16 out_samples;
    SKP_int16 *outs = 0;

    int total = 0;
    do {
        // 解码
        int ret = SKP_Silk_SDK_Decode(decoder_state, &dec_control,
                                      0, (SKP_uint8 *) input_buf, byteSize, output_buf,
                                      &out_samples);
        if (ret != 0) return -1;
        total += out_samples;
        outs += out_samples;

    } while (dec_control.moreInternalDecoderFrames);

    env->ReleaseByteArrayElements(input_, input_buf, 0);
    env->ReleaseShortArrayElements(output_, output_buf, 0);
    return total;
}

JNIEXPORT void JNICALL
Java_com_hj_silkdecode_SilkCodec_destroyEncoder(
        JNIEnv *env,
        jobject /* this */) {
    (void)env;
    if (encoder_state) {
        free(encoder_state);
        encoder_state = nullptr;
    }
}

JNIEXPORT void JNICALL
Java_com_hj_silkdecode_SilkCodec_destroyDecoder(
        JNIEnv *env,
        jobject /* this */) {
    (void)env;
    if (decoder_state) {
        free(decoder_state);
        decoder_state = nullptr;
    }
}

} // extern "C"


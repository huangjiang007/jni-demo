# opusCode 项目说明

`opusCode` 是一个 Android Kotlin Library 项目，用于在 Android 端录制、编码、解码和播放 Opus 音频。项目通过 JNI 调用 native 层的 Opus 编解码能力，并对上层提供录音任务、播放任务和 Opus 文件解码接口。

## 项目定位

- 项目类型：Android Library，可构建为 AAR。
- 包名/命名空间：`com.hj.opuscode`。
- 主要语言：Kotlin、C++。
- 核心能力：
  - 使用 `AudioRecord` 采集 16-bit PCM 音频。
  - 通过 JNI 调用 Opus encoder，将 PCM 编码为 Opus 数据。
  - 通过 JNI 调用 Opus decoder，将 Opus 数据解码为 PCM。
  - 使用 `AudioTrack` 播放 PCM 或解码后的 Opus 音频。
  - 可额外保存录制 PCM、解码后 PCM，便于排查音频问题。

## 环境与构建

当前 `build.gradle` 中的主要配置如下：

- `compileSdk 34`
- `minSdk 24`
- Java/Kotlin 目标版本：11
- Native 构建：CMake
- 支持 ABI：`armeabi-v7a`、`arm64-v8a`
- 依赖：
  - `androidx.core:core-ktx:1.10.1`
  - `androidx.appcompat:appcompat:1.6.1`

构建 AAR：

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

构建产物通常位于：

```text
build/outputs/aar/opusCode-debug.aar
build/outputs/aar/opusCode-release.aar
```

> 当前目录未包含 Gradle Wrapper 文件时，需要在上级工程中作为 module 构建，或使用本机已安装的 Gradle/Android Gradle Plugin 环境构建。

## 目录结构

```text
.
├── build.gradle
├── CMakeLists.txt
├── consumer-rules.pro
├── proguard-rules.pro
└── src
    ├── main
    │   ├── AndroidManifest.xml
    │   ├── cpp
    │   │   ├── opus-lib.cpp
    │   │   └── opus/include/
    │   ├── java/com/hj/opuscode
    │   │   ├── presenter/DecodeOpusPresenter.kt
    │   │   └── utils/
    │   │       ├── OpusPlayTask.kt
    │   │       ├── OpusRecorderTask.kt
    │   │       ├── OpusUtils.kt
    │   │       └── Uilts.kt
    │   └── jniLibs
    │       ├── arm64-v8a/libopus.so
    │       └── armeabi-v7a/libopus.so
    ├── androidTest/
    └── test/
```

## 核心模块

### `OpusUtils`

文件：`src/main/java/com/hj/opuscode/utils/OpusUtils.kt`

`OpusUtils` 是 Kotlin 层到 native 层的 JNI 入口，初始化时加载 `opusJni`：

```kotlin
System.loadLibrary("opusJni")
```

公开 native 方法：

- `createEncoder(sampleRateInHz, channelConfig, complexity): Long`
- `createDecoder(sampleRateInHz, channelConfig): Long`
- `encode(handle, lin, offset, encoded): Int`
- `decode(handle, encoded, lin): Int`
- `destroyEncoder(handle)`
- `destroyDecoder(handle)`

其中返回的 `Long` 是 native 层 encoder/decoder 指针句柄，使用完成后必须调用对应 destroy 方法释放。

### `opus-lib.cpp`

文件：`src/main/cpp/opus-lib.cpp`

native 层实现 JNI 方法，内部调用 Opus C API：

- `opus_encoder_create`
- `opus_encoder_ctl`
- `opus_encode`
- `opus_decoder_create`
- `opus_decode`
- `opus_encoder_destroy`
- `opus_decoder_destroy`

当前 encoder 主要参数：

- application：`OPUS_APPLICATION_RESTRICTED_LOWDELAY`
- VBR：关闭，使用 CBR
- bitrate：`32000`
- complexity：由 Kotlin 层传入，录音任务默认传 `3`
- signal：`OPUS_SIGNAL_VOICE`
- PCM 位深：16 bit
- DTX/FEC：关闭

### `DecodeOpusPresenter`

文件：`src/main/java/com/hj/opuscode/presenter/DecodeOpusPresenter.kt`

这是一个带默认实现的接口，负责读取文件并把数据回调给实现方。

主要常量和状态：

- `BUFFER_LENGTH = 80`
- `DEFAULT_OPUS_CHANNEL = 1`
- `audioSampleRate = 16000`

主要方法：

- `decodeOpusFile(path, newThreadRun = true)`：读取 Opus 文件并解码为 PCM。
- `readFile(path, newThreadRun = true)`：按 PCM 文件读取，不经过 Opus 解码。
- `cancelDecode()`：取消当前解码。
- `opusDecode(formatShortArray)`：每次解码/读取得到 PCM 数据时回调。
- `opusDecodeFinish()`：读取结束或异常结束时回调。

### `OpusRecorderTask`

文件：`src/main/java/com/hj/opuscode/utils/OpusRecorderTask.kt`

录音任务，实现 `Runnable`。启动后使用 `AudioRecord` 从麦克风读取 PCM，并通过 `OpusUtils.encode()` 编码后写入 Opus 文件。

构造参数：

```kotlin
OpusRecorderTask(
    opusAudioOpusPath: String,
    opusAudioPcmPath: String,
    defaultAudioSampleRate: Int = 16000
)
```

行为说明：

- 输入源：`MediaRecorder.AudioSource.MIC`
- 声道：单声道 `AudioFormat.CHANNEL_IN_MONO`
- 编码格式：`AudioFormat.ENCODING_PCM_16BIT`
- 默认采样率：`16000`
- 同时输出：
  - Opus 编码文件：`opusAudioOpusPath`
  - 原始 PCM 文件：`opusAudioPcmPath`
- 调用 `stop()` 后停止录音并释放 `AudioRecord`、encoder 和文件流。

使用示例：

```kotlin
val task = OpusRecorderTask(
    opusAudioOpusPath = "/sdcard/demo/audio.opus",
    opusAudioPcmPath = "/sdcard/demo/audio.pcm"
)

val thread = Thread(task)
thread.start()

// 停止录音
task.stop()
```

### `OpusPlayTask`

文件：`src/main/java/com/hj/opuscode/utils/OpusPlayTask.kt`

播放任务，实现 `Runnable` 和 `DecodeOpusPresenter`。启动后使用 `AudioTrack` 播放解码后的 PCM 数据，或者直接播放 PCM 文件。

构造参数：

```kotlin
OpusPlayTask(
    audioManager: AudioManager,
    opusAudioPath: String,
    recorderDecodedPcmFilePath: String?,
    isPCM: Boolean = false,
    defaultAudioSampleRate: Int = 16000
)
```

行为说明：

- `isPCM = false`：按 Opus 文件读取并解码播放。
- `isPCM = true`：按 PCM 文件直接读取播放。
- `recorderDecodedPcmFilePath` 非空且 `isPCM = false` 时，会额外保存解码后的 PCM 文件。
- 播放完成后会回调 `OnOpusPlayListener.onCompere()`。
- 调用 `stop()` 后停止播放、取消解码并释放 `AudioTrack` 和文件流。

使用示例：

```kotlin
val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

val playTask = OpusPlayTask(
    audioManager = audioManager,
    opusAudioPath = "/sdcard/demo/audio.opus",
    recorderDecodedPcmFilePath = "/sdcard/demo/decoded.pcm",
    isPCM = false
)

playTask.onOpusPlayListener = object : OpusPlayTask.OnOpusPlayListener {
    override fun onCompere() {
        // 播放完成
    }
}

Thread(playTask).start()

// 停止播放
playTask.stop()
```

### `Uilts`

文件：`src/main/java/com/hj/opuscode/utils/Uilts.kt`

工具对象，用于 `ByteArray` 和 `ShortArray` 之间转换：

- `byteArrayToShortArray(byteArray)`
- `shortArrayToByteArray(shortArray)`

音频 PCM 为 16-bit，因此 native 编解码接口使用 `ShortArray` 表示采样点，上层文件读写常使用 `ByteArray`。

## 数据流程

录音编码流程：

```text
MIC
 -> AudioRecord
 -> PCM ByteArray
 -> ShortArray
 -> OpusUtils.encode()
 -> JNI opus_encode()
 -> Opus ByteArray
 -> 文件
```

Opus 播放流程：

```text
Opus 文件
 -> BufferedInputStream
 -> OpusUtils.decode()
 -> JNI opus_decode()
 -> PCM ShortArray
 -> AudioTrack
```

PCM 播放流程：

```text
PCM 文件
 -> BufferedInputStream
 -> ShortArray
 -> AudioTrack
```

## Native 链接方式

`CMakeLists.txt` 中定义了 native 库 `opusJni`：

```cmake
add_library(opusJni SHARED src/main/cpp/opus-lib.cpp)
target_link_libraries(opusJni opus ${log-lib})
```

其中：

- `opusJni` 是项目自行编译出的 JNI 桥接库。
- `opus` 来自 `src/main/jniLibs/{ANDROID_ABI}/libopus.so`。
- `opus/include` 提供 native 编译所需头文件。

项目还设置了：

```cmake
set_target_properties(opusJni PROPERTIES LINK_FLAGS "-Wl,-z,max-page-size=16384")
```

这有助于适配部分较新 Android 设备/系统对 native library page size 的要求。

## 接入注意事项

1. 应用侧需要申请并处理录音权限：

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

如果文件路径位于外部存储，还需要根据目标 Android 版本处理对应的存储权限或使用应用私有目录。

2. 当前支持 ABI 为：

```text
armeabi-v7a
arm64-v8a
```

如果宿主 App 配置了其他 ABI，需要同步补齐 `libopus.so` 或限制 ABI。

3. 录制和播放都应在线程中执行。

`OpusRecorderTask` 和 `OpusPlayTask` 都实现了 `Runnable`，不要直接在主线程调用 `run()`。

4. native 句柄必须释放。

直接使用 `OpusUtils` 时，`createEncoder/createDecoder` 返回的 handle 必须通过 `destroyEncoder/destroyDecoder` 释放。

5. 文件格式不是标准 Ogg Opus 容器。

当前实现是按固定缓冲读取/写入 Opus 编码帧数据，并没有封装为 `.ogg` 容器，也没有写入每帧长度信息。因此这个文件格式更适合项目内部成对录制/播放，不一定能被通用播放器直接识别。

6. 解码读取固定 `BUFFER_LENGTH = 80`。

`DecodeOpusPresenter` 每次从文件读取 80 字节并尝试解码。若后续调整编码输出帧大小或码率，需要同步评估读取策略，否则可能导致解码失败或音频异常。

7. 当前源码中部分中文注释存在编码显示异常。

不影响编译逻辑，但建议后续统一源码编码为 UTF-8 并修复注释，降低维护成本。

## 可改进点

- 为 Opus 文件增加帧长度头或改用 Ogg Opus 容器，提升文件兼容性和解码可靠性。
- `OpusRecorderTask` 写入 PCM 时可按实际读取长度写入，而不是每次写完整 `audioBuffer`。
- `opus-lib.cpp` 中 `encode()` 在提前返回前应释放已获取的 JNI array，避免异常路径资源未释放。
- `DecodeOpusPresenter` 的状态目前放在 companion object 中，多实例并发解码时可能互相影响，可改为实例状态。
- 增加录音权限检查、AudioRecord 初始化状态检查和错误回调。
- 增加单元测试或集成测试覆盖字节转换、文件读写和 JNI 生命周期。

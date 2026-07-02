# For more information about using CMake with Android Studio, read the
# documentation: https://d.android.com/studio/projects/add-native-code.html.
# For more examples on how to use CMake, see https://github.com/android/ndk-samples.

# 设置CMake最低版本要求
cmake_minimum_required(VERSION 3.22.1)

# 声明项目名称并启用语言支持
project("silkDecode" LANGUAGES C CXX ASM)

# 设置C/C++标准
set(CMAKE_C_STANDARD 99)
set(CMAKE_CXX_STANDARD 17)

# 添加编译选项
add_compile_options(-Wall -Wextra -Werror=format-security -fstack-protector-strong)

# 添加Opus库头文件路径
set(OPUS_INCLUDE_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../../../../opuscode/src/main/cpp/include)
include_directories(${OPUS_INCLUDE_DIR})

# 添加SILK库接口头文件（interface目录）
set(SILK_INTERFACE_HEADERS
        ${CMAKE_CURRENT_SOURCE_DIR}/interface/SKP_Silk_SDK_API.h
        ${CMAKE_CURRENT_SOURCE_DIR}/interface/SKP_Silk_control.h
        ${CMAKE_CURRENT_SOURCE_DIR}/interface/SKP_Silk_errors.h
        ${CMAKE_CURRENT_SOURCE_DIR}/interface/SKP_Silk_typedef.h
)

# 添加SILK库源码头文件（src目录）
set(SILK_SRC_HEADERS
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_AsmHelper.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_AsmPreproc.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_Inlines.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_PLC.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_SigProc_FIX.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_common_pitch_est_defines.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_define.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_macros.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_macros_arm.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_main.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_main_FIX.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_pitch_est_defines.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_rom.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_structs.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_setup_complexity.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_structs.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_structs_FIX.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB0_10.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB0_16.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB1_10.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB1_16.h
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tuning_parameters.h
)

# 添加SILK库C源文件（按字母顺序排列）
set(SILK_C_SOURCES
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_A2NLSF.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_CNG.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_HP_variable_cutoff_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LBRR_reset.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LPC_inv_pred_gain.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LPC_synthesis_filter.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LPC_synthesis_order16.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LP_variable_cutoff.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LSF_cos_table.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LTP_analysis_filter_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_LTP_scale_ctrl_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_MA.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF2A.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF2A_stable.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_MSVQ_decode.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_MSVQ_encode_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_VQ_rate_distortion_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_VQ_sum_error_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_VQ_weights_laroia.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_stabilize.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NSQ.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NSQ_del_dec.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_PLC.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_VAD.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_VQ_nearest_neighbor_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_ana_filt_bank_1.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_apply_sine_window.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_array_maxabs.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_autocorr.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_biquad.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_biquad_alt.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_burg_modified.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_bwexpander.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_bwexpander_32.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_code_signs.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_control_audio_bandwidth.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_control_codec_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_corrMatrix_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_create_init_destroy.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_dec_API.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_core.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_frame.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_parameters.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_pitch.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_pulses.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decoder_set_fs.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_detect_SWB_input.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_div_oabi.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_enc_API.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_encode_frame_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_encode_parameters.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_encode_pulses.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_find_LPC_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_find_LTP_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_find_pitch_lags_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_find_pred_coefs_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_gain_quant.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_init_encoder_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_inner_prod_aligned.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_interpolate.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_k2a.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_k2a_Q16.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_lin2log.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_log2lin.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_noise_shape_analysis_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_pitch_analysis_core.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_pitch_est_tables.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_prefilter_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_process_NLSFs_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_process_gains_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_quant_LTP_gains_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_range_coder.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_regularize_correlations_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_down2.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_down2_3.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_down3.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_AR2.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_ARMA4.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_IIR_FIR.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_copy.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_down4.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_down_FIR.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_up2_HQ.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_up4.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_rom.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_up2.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_residual_energy16_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_residual_energy_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_scale_copy_vector16.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_scale_vector.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_schur.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_schur64.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_shell_coder.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_sigm_Q15.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_solve_LS_FIX.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_sort.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_sum_sqr_shift.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_LTP.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB0_10.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB0_16.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB1_10.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_NLSF_CB1_16.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_gain.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_other.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_pitch_lag.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_pulses_per_block.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_sign.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_tables_type_offset.c
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_warped_autocorrelation_FIX.c
)

# 添加SILK库ARM汇编源文件（按字母顺序排列）
set(SILK_ASM_SOURCES
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_A2NLSF_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_MA_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_NLSF_VQ_sum_error_FIX_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_allpass_int_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_ana_filt_bank_1_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_array_maxabs_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_clz_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_decode_core_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_inner_prod_aligned_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_lin2log_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_prefilter_FIX_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_down2_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_AR2_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_ARMA4_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_IIR_FIR_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_down_FIR_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_private_up2_HQ_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_rom_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_resampler_up2_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_schur64_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_sigm_Q15_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_sum_sqr_shift_arm.S
        ${CMAKE_CURRENT_SOURCE_DIR}/src/SKP_Silk_warped_autocorrelation_FIX_arm.S
)

# 设置头文件包含目录
include_directories(
        ${CMAKE_CURRENT_SOURCE_DIR}/interface
        ${CMAKE_CURRENT_SOURCE_DIR}/src
)

# 创建SILK静态库
add_library(silk_static STATIC
        ${SILK_C_SOURCES}
        ${SILK_INTERFACE_HEADERS}
        ${SILK_SRC_HEADERS}
)

# 根据目标架构添加汇编文件
if (ANDROID_ABI STREQUAL "armeabi-v7a" OR ANDROID_ABI STREQUAL "arm64-v8a")
    # 为ARM架构添加汇编源文件
    target_sources(silk_static PRIVATE ${SILK_ASM_SOURCES})
    # 为汇编文件设置语言属性
    set_source_files_properties(${SILK_ASM_SOURCES} PROPERTIES LANGUAGE ASM)
endif ()

# 设置SILK库的编译选项和宏定义
# EMBEDDED_ARM值说明：
# - EMBEDDED_ARM=8: ARM64架构 (arm64-v8a) - 支持完整的ARM64汇编优化
# - EMBEDDED_ARM=7: ARM32架构 (armeabi-v7a) - 支持ARMv7汇编优化
# - 不设置EMBEDDED_ARM: 非ARM架构 (x86, x86_64等) - 使用C语言实现
if (ANDROID_ABI STREQUAL "arm64-v8a")
    # ARM64架构支持，包含完整的ARM64汇编优化
    target_compile_definitions(silk_static PRIVATE
            HAVE_CONFIG_H
            ANDROID
            _ANDROID
            EMBEDDED_ARM=8
    )
    # ARM64特定编译选项
    target_compile_options(silk_static PRIVATE
            -march=armv8-a
            -mtune=cortex-a53
            -O3
            -ffast-math
            -fPIC
    )
elseif (ANDROID_ABI STREQUAL "armeabi-v7a")
    # ARM32架构支持 (armeabi-v7a)
    target_compile_definitions(silk_static PRIVATE
            HAVE_CONFIG_H
            ANDROID
            _ANDROID
            EMBEDDED_ARM=7
    )
    # ARM32特定编译选项
    target_compile_options(silk_static PRIVATE
            -march=armv7-a
            -mfpu=neon
            -mfloat-abi=softfp
            -O3
            -ffast-math
            -fPIC
    )
else ()
    # 对于其他架构（如x86, x86_64等），不设置EMBEDDED_ARM，使用C语言实现
    target_compile_definitions(silk_static PRIVATE
            HAVE_CONFIG_H
            ANDROID
            _ANDROID
    )
    # 通用编译选项
    target_compile_options(silk_static PRIVATE
            -O3
            -ffast-math
    )
endif ()

# 创建JNI共享库
add_library(${CMAKE_PROJECT_NAME} SHARED
        native-lib.cpp
)


# 链接SILK静态库到JNI共享库
target_link_libraries(${CMAKE_PROJECT_NAME}
        silk_static
        android
        log
)

# 设置JNI库的输出名称和路径
set_target_properties(${CMAKE_PROJECT_NAME} PROPERTIES
        OUTPUT_NAME "silkDecode"
        LINK_FLAGS "-Wl,-z,max-page-size=16384"
        LIBRARY_OUTPUT_DIRECTORY "${CMAKE_CURRENT_SOURCE_DIR}/../jniLibs/${ANDROID_ABI}"
)

# 为不同架构设置特定的链接选项
if (ANDROID_ABI STREQUAL "arm64-v8a")
    target_link_options(${CMAKE_PROJECT_NAME} PRIVATE
            -Wl,--gc-sections
            -Wl,--strip-all
    )
elseif (ANDROID_ABI STREQUAL "armeabi-v7a")
    target_link_options(${CMAKE_PROJECT_NAME} PRIVATE
            -Wl,--gc-sections
            -Wl,--strip-all
            -Wl,--fix-cortex-a8
    )
endif ()

# 添加安装规则
install(TARGETS ${CMAKE_PROJECT_NAME}
        LIBRARY DESTINATION ${CMAKE_INSTALL_LIBDIR}
        ARCHIVE DESTINATION ${CMAKE_INSTALL_LIBDIR}
)

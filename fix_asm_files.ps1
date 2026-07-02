# PowerShell script to fix ARM assembly files for arm64 support

$files = @(
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_down2_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_array_maxabs_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_rom_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_A2NLSF_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_up2_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_private_IIR_FIR_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_schur64_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_private_AR2_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_inner_prod_aligned_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_allpass_int_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_warped_autocorrelation_FIX_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_private_down_FIR_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_lin2log_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_private_up2_HQ_arm.S",
    "E:/work/code/2025/MyNative/silkdecode/src/main/cpp/src/SKP_Silk_resampler_private_ARMA4_arm.S"
)

foreach ($file in $files) {
    if (Test-Path $file) {
        Write-Host "Fixing $file"
        $content = Get-Content $file -Raw
        $newContent = $content -replace '#if defined\(__arm__\)', '#if defined(__arm__) || defined(__aarch64__)'
        Set-Content $file $newContent -NoNewline
        Write-Host "Fixed $file"
    } else {
        Write-Host "File not found: $file"
    }
}

Write-Host "All ARM assembly files have been fixed for arm64 support."
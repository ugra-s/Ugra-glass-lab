# Ugra Glass Lab — V11 phase 1
Standalone rendering prototype, not the downloader. Different application ID (com.ugra.glasslab) so it installs alongside GIF2Sticker V10. No network permissions, media access, FFmpeg, or WhatsApp provider. Four sample tabs, live backdrop refraction, spring selection movement, drag selection, haptics and settings to tune blur/refraction or disable glass. Scroll colorful sample shapes under the bar. The selected pill is a translucent overlay, not a second refractive lens.

Create a NEW repository and upload the contents of this directory at its root. Upload .github/workflows/build.yml at the exact path separately if needed. Actions artifact: Ugra-Glass-Lab-APK. Install alongside V10. Do not upload into twtw/main. No Android build or device testing performed in authoring environment.

Dependencies: Kyant0 Backdrop 1.0.6 and Shapes 1.2.0, Apache-2.0. https://github.com/Kyant0/AndroidLiquidGlass . Build configuration cross-checked against https://github.com/vvccwang/android-liquid-glass/blob/main/references/full-example.md . No BitChord application code copied. This prototype uses original sample artwork generated in Compose.

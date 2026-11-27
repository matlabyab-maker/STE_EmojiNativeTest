# STE — Simple Text Editor

Lightweight native Android text and source-code editor.

## Emoji support
The editor uses `EmojiEditText` from AndroidX Emoji2 with the bundled emoji font. Emoji metadata/font loading starts automatically at app startup; replace-all processing renders supported emoji sequences from the bundled font instead of depending on the device's older system emoji font. This covers supplementary-plane code points, variation selectors, flags, and supported ZWJ combinations. Emoji presentation can still vary for sequences newer than the bundled Emoji2 data. Emoji spans are visual only: opening, editing, searching, sharing, and saving preserve the underlying Unicode text (subject to the selected text encoding).

## Editor appearance
- Continuous full-spectrum HSV color strip; tap or drag to select a background color.
- Compact single-row editor toolbar.
- Text size setting from 10 sp to 36 sp, saved between launches.
- Basic syntax coloring for common source-code tokens.

## Build
Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.9, Java 17, compileSdk 35, minSdk 23.


## Emoji isolation test (STE_EmojiNativeTest_v1.2)
This diagnostic build uses Android platform EditText, removes EmojiCompat dependencies, and disables automatic syntax highlighting in the editor. It is intended only to compare emoji rendering against the normal STE build; it is not a replacement release.

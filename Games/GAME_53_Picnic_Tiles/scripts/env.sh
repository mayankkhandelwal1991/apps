# Source this before building: uses Android Studio's bundled JDK 21 (system JDK 11 is too old
# for AGP 8.x and firebase-tools). Override JAVA_HOME / ANDROID_SDK_ROOT if your paths differ.
export JAVA_HOME="${UDHAAROS_JAVA_HOME:-$HOME/TOOLS/android-studio-2024.3.2.14-linux/android-studio/jbr}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/TOOLS/android_sdk}"
export PATH="$JAVA_HOME/bin:$ANDROID_SDK_ROOT/platform-tools:$PATH"

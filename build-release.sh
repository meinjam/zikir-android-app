#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

export JAVA_HOME="${JAVA_HOME:-$HOME/tools/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
APK_PATH="app/build/outputs/apk/release/app-release.apk"

MODE="release"
RUN_TESTS=1
DO_INSTALL=1
GRADLE_RAN=0
GRADLE_PID=""
WATCH_FIFO=""

cleanup() {
  if [ -n "$GRADLE_PID" ]; then
    kill "$GRADLE_PID" 2>/dev/null || true
    wait "$GRADLE_PID" 2>/dev/null || true
    GRADLE_PID=""
  fi
  if [ -n "$WATCH_FIFO" ]; then
    rm -f "$WATCH_FIFO"
    WATCH_FIFO=""
  fi
  if [ "$GRADLE_RAN" -eq 1 ]; then
    echo "==> Stopping Gradle daemon to free RAM..."
    ./gradlew --stop || true
  fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

for arg in "$@"; do
  case "$arg" in
    --debug)
      MODE="debug"
      ;;
    --watch)
      MODE="watch"
      ;;
    --no-install)
      DO_INSTALL=0
      ;;
    --skip-tests)
      RUN_TESTS=0
      ;;
    -h|--help)
      cat << 'EOF'
Usage: ./build-release.sh [OPTIONS]

Build, verify, and optionally install Zikir APK.

Options:
  --debug        Build/install Zikir Dev (debug APK) instead of signed release APK
  --watch        Watch files, auto-install Zikir Dev via USB, and auto-launch on save
  --no-install   Build and verify only; skip adb install
  --skip-tests   Skip ./gradlew testDebugUnitTest
  -h, --help     Show this help message
EOF
      exit 0
      ;;
    *)
      echo "Unknown option: $arg" >&2
      echo "Run './build-release.sh --help' for usage." >&2
      exit 1
      ;;
  esac
done

if [ ! -d "$JAVA_HOME" ]; then
  echo "ERROR: JAVA_HOME not found at $JAVA_HOME" >&2
  exit 1
fi

if [ ! -d "$ANDROID_HOME" ]; then
  echo "ERROR: ANDROID_HOME not found at $ANDROID_HOME" >&2
  exit 1
fi

TASKS=()
if [ "$RUN_TESTS" -eq 1 ]; then
  TASKS+=("testDebugUnitTest")
fi

if [ "$MODE" = "watch" ]; then
  if ! adb devices 2>/dev/null | awk 'NR>1 && $2=="device"{found=1} END{exit !found}'; then
    echo "ERROR: No online ADB device found. Connect your phone with USB debugging enabled." >&2
    exit 1
  fi
  echo "==> Watching for changes... Press Ctrl+C to stop."
  WATCH_FIFO="$(mktemp -u "${TMPDIR:-/tmp}/zikir-watch.XXXXXX")"
  mkfifo "$WATCH_FIFO"
  GRADLE_RAN=1
  ./gradlew -t installDebug --parallel >"$WATCH_FIFO" 2>&1 &
  GRADLE_PID=$!
  while IFS= read -r line; do
    echo "$line"
    case "$line" in
      *"BUILD SUCCESSFUL"*)
        echo "==> Launching Zikir Dev (com.injam.zikir.app.debug)..."
        adb shell am start -n com.injam.zikir.app.debug/com.zikir.app.MainActivity >/dev/null 2>&1 || true
        ;;
    esac
  done <"$WATCH_FIFO"
  wait "$GRADLE_PID" || true
  GRADLE_PID=""
  exit 0
fi

if [ "$MODE" = "debug" ]; then
  if [ "$DO_INSTALL" -eq 1 ] && adb devices 2>/dev/null | awk 'NR>1 && $2=="device"{found=1} END{exit !found}'; then
    TASKS+=("installDebug")
    echo "==> Running: ./gradlew ${TASKS[*]}"
    GRADLE_RAN=1
    ./gradlew "${TASKS[@]}"
    echo "==> Installed Zikir Dev (com.injam.zikir.app.debug)"
    adb shell am start -n com.injam.zikir.app.debug/com.zikir.app.MainActivity >/dev/null 2>&1 || true
  else
    TASKS+=("assembleDebug")
    echo "==> Running: ./gradlew ${TASKS[*]}"
    GRADLE_RAN=1
    ./gradlew "${TASKS[@]}"
    echo "==> Built: app/build/outputs/apk/debug/app-debug.apk"
    if [ "$DO_INSTALL" -eq 1 ]; then
      echo "==> No online ADB device found; skipped install."
    fi
  fi
  exit 0
fi

if [ ! -f "keystore.properties" ] || [ ! -f "keystore/zikir-release.jks" ]; then
  echo "ERROR: Missing keystore.properties or keystore/zikir-release.jks" >&2
  exit 1
fi

TASKS+=("assembleRelease")
echo "==> Running: ./gradlew ${TASKS[*]}"
GRADLE_RAN=1
./gradlew "${TASKS[@]}"

echo "==> APK Size:"
ls -lh "$APK_PATH"

echo "==> Verifying signature:"
"$BUILD_TOOLS/apksigner" verify --verbose "$APK_PATH" | grep -E "Verifies|Scheme v2|Number of signers"

echo "==> Checking permissions (ensuring zero INTERNET permission):"
if "$BUILD_TOOLS/aapt2" dump permissions "$APK_PATH" | grep -q "android.permission.INTERNET"; then
  echo "ERROR: android.permission.INTERNET found in release APK!" >&2
  exit 1
fi
echo "OK: Zero INTERNET permission"

if [ "$DO_INSTALL" -eq 1 ]; then
  if adb devices 2>/dev/null | awk 'NR>1 && $2=="device"{found=1} END{exit !found}'; then
    echo "==> Installing release APK via ADB..."
    adb install -r "$APK_PATH"
    echo "==> Done! Signed Zikir (com.injam.zikir.app) installed."
  else
    echo "==> No online ADB device found; skipped install."
    echo "==> APK ready at: $SCRIPT_DIR/$APK_PATH"
  fi
else
  echo "==> Done! APK ready at: $SCRIPT_DIR/$APK_PATH"
fi

#!/bin/bash
# ============================================
# Gradle Wrapper Setup Script
# 自动配置 Gradle Wrapper 文件
# ============================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_DIR="$SCRIPT_DIR/gradle/wrapper"
GRADLE_VERSION="8.2"

echo "============================================"
echo "  Gradle Wrapper Setup"
echo "  Version: $GRADLE_VERSION"
echo "============================================"
echo ""

mkdir -p "$WRAPPER_DIR"

# 方法一：如果已安装 Gradle，使用 gradle wrapper 命令
if command -v gradle &> /dev/null; then
    echo "[INFO] Gradle found, generating wrapper..."
    cd "$SCRIPT_DIR"
    gradle wrapper --gradle-version "$GRADLE_VERSION"
    echo "[OK] Gradle Wrapper generated successfully!"
    chmod +x "$SCRIPT_DIR/gradlew"
    exit 0
fi

# 方法二：从 Gradle 官方源下载并提取 gradle-wrapper.jar
echo "[INFO] Downloading Gradle distribution to extract wrapper..."

GRADLE_ZIP="gradle-${GRADLE_VERSION}-bin.zip"
GRADLE_URL="https://services.gradle.org/distributions/${GRADLE_ZIP}"
TMP_DIR="/tmp/gradle-setup-$$"

mkdir -p "$TMP_DIR"

# 尝试用 curl 下载
DOWNLOAD_SUCCESS=false
if command -v curl &> /dev/null; then
    echo "[INFO] Using curl to download..."
    if curl -L --max-time 120 --retry 3 "$GRADLE_URL" -o "$TMP_DIR/$GRADLE_ZIP" 2>/dev/null; then
        DOWNLOAD_SUCCESS=true
    fi
elif command -v wget &> /dev/null; then
    echo "[INFO] Using wget to download..."
    if wget --timeout=120 --tries=3 "$GRADLE_URL" -O "$TMP_DIR/$GRADLE_ZIP" 2>/dev/null; then
        DOWNLOAD_SUCCESS=true
    fi
fi

if [ "$DOWNLOAD_SUCCESS" = true ] && [ -f "$TMP_DIR/$GRADLE_ZIP" ]; then
    echo "[INFO] Extracting gradle-wrapper.jar..."
    if command -v unzip &> /dev/null; then
        unzip -o "$TMP_DIR/$GRADLE_ZIP" "gradle-${GRADLE_VERSION}/lib/gradle-wrapper-*.jar" -d "$TMP_DIR/extract/" > /dev/null 2>&1
        # Find and copy the wrapper jar
        WRAPPER_JAR=$(find "$TMP_DIR/extract" -name "gradle-wrapper-*.jar" 2>/dev/null | head -1)
        if [ -n "$WRAPPER_JAR" ]; then
            cp "$WRAPPER_JAR" "$WRAPPER_DIR/gradle-wrapper.jar"
            echo "[OK] gradle-wrapper.jar extracted successfully!"
            chmod +x "$SCRIPT_DIR/gradlew"
            rm -rf "$TMP_DIR"
            echo "[OK] Setup complete. You can now use ./gradlew"
            exit 0
        fi
    fi
fi

# 清理临时文件
rm -rf "$TMP_DIR"

# 方法三：提供手动操作说明
echo "[WARN] Automatic download failed."
echo ""
echo "╔══════════════════════════════════════════════════════════════╗"
echo "║              MANUAL SETUP REQUIRED                           ║"
echo "╠══════════════════════════════════════════════════════════════╣"
echo "║                                                              ║"
echo "║  Option A: Open in Android Studio (RECOMMENDED)              ║"
echo "║    File → Open → Select 'WordMemorizer/' directory           ║"
echo "║    Android Studio will auto-generate the Gradle Wrapper.     ║"
echo "║                                                              ║"
echo "║  Option B: Install Gradle and run:                           ║"
echo "║    cd WordMemorizer                                          ║"
echo "║    gradle wrapper --gradle-version $GRADLE_VERSION               ║"
echo "║                                                              ║"
echo "║  Option C: Manually download gradle-wrapper.jar from:         ║"
echo "║    https://services.gradle.org/distributions/$GRADLE_ZIP       ║"
echo "║    Extract: gradle-$GRADLE_VERSION/lib/gradle-wrapper-*.jar      ║"
echo "║    Copy to: $WRAPPER_DIR/                                    ║"
echo "║                                                              ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

exit 1

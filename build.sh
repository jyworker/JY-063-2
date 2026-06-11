#!/bin/bash
# 四顶棋 - 构建脚本
# 用法: ./build.sh [clean]

set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
OUT_DIR="$PROJECT_DIR/out/production"
JAR_FILE="$PROJECT_DIR/四顶棋.jar"
MAIN_CLASS="code.GameMain"
MANIFEST="$PROJECT_DIR/src/META-INF/MANIFEST.MF"

# 清理
if [ "$1" = "clean" ]; then
    echo "==> 清理构建产物..."
    rm -rf "$OUT_DIR"
    rm -f "$JAR_FILE"
    echo "完成"
    exit 0
fi

echo "==> 创建输出目录..."
mkdir -p "$OUT_DIR"

echo "==> 编译 Java 源文件..."
javac -d "$OUT_DIR" -sourcepath "$PROJECT_DIR/src" \
    "$PROJECT_DIR/src/code/GameMain.java"

echo "==> 拷贝资源文件..."
cp -r "$PROJECT_DIR/src/resource" "$OUT_DIR/resource"

echo "==> 打包 JAR..."
jar cfm "$JAR_FILE" "$MANIFEST" -C "$OUT_DIR" .

echo "==> 构建成功: $JAR_FILE"
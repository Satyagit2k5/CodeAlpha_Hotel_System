#!/bin/bash
# compile.sh – Compile the Hotel Management System
set -e

SRC_DIR="src"
OUT_DIR="out"

echo "Compiling Hotel Management System..."
mkdir -p "$OUT_DIR"

find "$SRC_DIR" -name "*.java" | xargs javac -d "$OUT_DIR" -cp "$SRC_DIR"

echo "Compilation successful! Output: $OUT_DIR/"
echo ""
echo "Run GUI    : java -cp out hotel.gui.HotelManagementSystem"
echo "Run CLI    : java -cp out hotel.HotelManagementCLI"

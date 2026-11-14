#!/usr/bin/env bash
echo "========================================================"
echo "  BOOLBET88 - Back-Office Database Management System"
echo "  Pemrograman Berorientasi Objek (Java Swing + MySQL)"
echo "========================================================"
echo ""

mkdir -p bin

echo "[1/2] Mengompilasi seluruh source code Java..."
javac -encoding UTF-8 -cp "lib/*" -d bin src/boolbet88/util/*.java src/boolbet88/model/*.java src/boolbet88/view/*.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Kompilasi gagal! Periksa sintaks atau classpath Anda."
    exit 1
fi

echo "[2/2] Menjalankan aplikasi BOOLBET88..."
echo ""
java -cp "bin:lib/*" boolbet88.view.LoginForm

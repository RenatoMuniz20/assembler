#!/bin/sh
# Compila o montador usando apenas o JDK (Linux, macOS ou Git Bash).
set -e
cd "$(dirname "$0")"
rm -rf target/classes
javac --release 17 -encoding UTF-8 -d target/classes \
      --source-path src/main/java src/main/java/assembler/main/Main.java
echo "Compilado com sucesso em target/classes"

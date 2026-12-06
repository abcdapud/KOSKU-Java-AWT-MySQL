#!/bin/sh
# Mode demo tanpa MySQL (data di memori).
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java') || exit 1
java -cp out id.kosku.Main --demo

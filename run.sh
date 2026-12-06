#!/bin/sh
# Linux/macOS: kompilasi dan jalankan dengan MySQL. Gunakan ./run-demo.sh untuk mode demo.
cd "$(dirname "$0")" || exit 1
[ -f config/db.properties ] || { echo "Salin config/db.properties.example menjadi config/db.properties lalu isi password."; exit 1; }
rm -rf out && mkdir out
javac -encoding UTF-8 -cp lib/mysql-connector-j-8.4.0.jar -d out $(find src/main/java -name '*.java') || exit 1
java -cp "out:lib/mysql-connector-j-8.4.0.jar" id.kosku.Main

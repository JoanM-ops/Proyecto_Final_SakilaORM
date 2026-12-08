#!/usr/bin/env bash
# Compila, genera el JAR y el javadoc. Requiere JDK 17+ y el driver JDBC en lib/.
set -e
cd "$(dirname "$0")"
rm -rf out dist docs/api && mkdir -p out dist
DRV=$(ls lib/*.jar | head -1)
javac -encoding UTF-8 -cp "$DRV" -d out $(find src -name "*.java")
printf 'Main-Class: com.sakila.Main\nClass-Path: ../%s\n' "$DRV" > out/manifest.txt
jar cfm dist/SakilaORM.jar out/manifest.txt -C out com
javadoc -quiet -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -d docs/api -sourcepath src -subpackages com.sakila -cp "$DRV" 2>/dev/null || true
echo "Listo: dist/SakilaORM.jar  |  javadoc en docs/api/index.html"
echo "Ejecutar:  java -jar dist/SakilaORM.jar   (con config.properties en la carpeta actual)"

#!/bin/sh
# Compila y ejecuta el programa y las pruebas (Linux / macOS / Git Bash).
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
echo ">>> Programa principal"
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out editormapas.aplicacion.Principal
echo
echo ">>> Pruebas"
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out pruebas.PruebasFlyweight

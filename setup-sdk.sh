#!/usr/bin/env bash
set -euo pipefail
SDK="${SDK_CACHE:-/tmp/photoflow-sdk}"
mkdir -p "$SDK"; cd "$SDK"
fetch(){ test -s "$2" || curl -fL --retry 2 "$1" -o "$2"; }
fetch https://dl.google.com/android/repository/platform-36_r02.zip platform-36.zip
fetch https://dl.google.com/android/repository/build-tools_r35_linux.zip tools.zip
fetch https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar ecj.jar
fetch https://repo.maven.apache.org/maven2/com/microsoft/onnxruntime/onnxruntime-android/1.21.1/onnxruntime-android-1.21.1.aar ort.aar
unzip -oq platform-36.zip; unzip -oq tools.zip
mkdir -p ort; unzip -oq ort.aar -d ort

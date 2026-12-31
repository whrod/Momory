#!/usr/bin/env bash
set -euo pipefail
SDK="${SDK_CACHE:-/tmp/photoflow-sdk}"
mkdir -p "$SDK"; cd "$SDK"
fetch(){ test -s "$2" || curl -fL --retry 2 "$1" -o "$2"; }
fetch https://dl.google.com/android/repository/platform-35_r02.zip platform.zip
fetch https://dl.google.com/android/repository/build-tools_r35_linux.zip tools.zip
fetch https://repo.maven.apache.org/maven2/org/tensorflow/tensorflow-lite/2.14.0/tensorflow-lite-2.14.0.aar tflite.aar
fetch https://repo.maven.apache.org/maven2/org/tensorflow/tensorflow-lite-api/2.14.0/tensorflow-lite-api-2.14.0.aar tflite-api.aar
fetch https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar ecj.jar
unzip -oq platform.zip; unzip -oq tools.zip
mkdir -p lite api; unzip -oq tflite.aar -d lite; unzip -oq tflite-api.aar -d api

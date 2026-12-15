#!/bin/bash
set -eu
cd "$(dirname "$0")"
rm -rf classes dist buildtools
mkdir classes buildtools
javac --release 8 -cp "$2" -d buildtools tools/*.java stub/*.java
javac --release 8 -cp "$1:buildtools:$2" -d classes src/*.java
cp tools/names.tsv .
java -cp "buildtools:classes:$1:$2" Remap $(find classes -name '*.class') > remap.log
rm names.tsv
java -cp "buildtools:$2" Patch "$1"
python3 pack.py "$1" "$3"
java -cp "buildtools:$2" UniqueMembers "$3"

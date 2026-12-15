#!/bin/bash
# Run after build.sh. Args: output jar, mapped forge + dependencies + ASM classpath, path to mapped Forge jar.
set -eu
cd "$(dirname "$0")"
python3 tests/resources.py "$1"
python3 tests/route.py "$1"
python3 tests/power58.py "$1"
python3 tests/capsules.py "$1"
javac --release 8 -cp "buildtools:$1:$2" -d buildtools tests/*.java
java -cp "buildtools:$2" UniqueMembers "$1"
java -Xverify:all -cp "buildtools:$1:$2" MonitorLoad
java -cp "buildtools:$2" Bytecode "$1"
java -cp "buildtools:$1:$2" org.sonicraft.backport.Grid studiobuilding1,3,1,34297211,4 district48_scrap_brain_factory_building_1,3,1,97133614,3
java -ea -cp "buildtools:$1:$2" org.sonicraft.backport.Policy
java -ea -cp "buildtools:$1:$2" Progress "$1"
cp tools/names.tsv .
java -cp "buildtools:$2" Mc "$3" > reference.log
rm names.tsv
(cd dist && jar cf ../new.jar org/sonicraft/backport/P5*.class org/sonicraft/backport/{Features45,EggPawn46,CharacterMonitor43,CuddleRender42,MobiusBadnikSpawner,EggroboModel48}*.class org/sonicraft/backport/Physics43.class org/sonicraft/backport/LegacyCharacter\$Tails.class org/sonicraft/backport/CityComplexWorldgen.class org/sonicraft/backport/Companions42*.class org/sonicraft/backport/IslandPortal49*.class)
java -cp "buildtools:$2" LinkCheck new.jar mcSRG.jar "$1"

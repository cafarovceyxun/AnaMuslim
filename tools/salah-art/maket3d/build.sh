#!/bin/zsh
# Bütün təharət kadrlarını çəkir və composeResources/drawable/dr_salah_*.xml kimi yazır (~1 dəq).
# Bir kadr: ./build.sh wudu_face     Baxış üçün: kid wudu_face /tmp/a.png 1200
set -e
D=${0:a:h}; R=$D/../../..; O=$R/shared/src/commonMain/composeResources/drawable; T=$(mktemp -d); trap "rm -rf $T" EXIT
clang++ -O3 -ffast-math -std=c++20 $D/scenes3d.cpp -lz -o $T/maket
names=($@); [ $#names -eq 0 ] && names=($($T/maket))
print -l $names | xargs -P 4 -I{} $T/maket {} $T/{}.xml 1400
for n in $names; do mv $T/$n.xml $O/dr_salah_$n.xml; done

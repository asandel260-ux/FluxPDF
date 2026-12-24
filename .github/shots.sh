set -e
P=com.aistudio.fluxpdf.vqxrtk
adb shell wm size 720x1600
adb shell wm density 320
adb shell cmd uimode night yes
adb install -r app/build/outputs/apk/debug/app-debug.apk
mkdir -p shots
snap() { sleep 5; adb exec-out screencap -p > "shots/$1.png"; }
tap() { adb shell input tap "$1" "$2"; }
adb shell monkey -p $P -c android.intent.category.LAUNCHER 1
sleep 12; snap 1-home
tap 294 1510; snap 2-library
tap 467 1510; snap 3-settings
tap 122 1510; sleep 2; tap 300 600; sleep 5; snap 4-reader
tap 452 1506; snap 5-display

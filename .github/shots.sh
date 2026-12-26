set -e
P=com.aistudio.fluxpdf.vqxrtk
adb shell wm size 720x1600
adb shell wm density 320
adb shell cmd uimode night yes
adb install -r app/build/outputs/apk/debug/app-debug.apk
mkdir -p shots
snap() { sleep 5; adb exec-out screencap -p > "shots/$1.png"; }
tap() { adb shell input tap "$1" "$2"; }
# tap whatever shows this text or description
t() {
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1 || true
  xy=$(adb shell cat /sdcard/u.xml | python3 -c 'import sys,re
for n in re.findall(r"<node [^>]*>",sys.stdin.read()):
    if re.search(r"(text|content-desc)=\"%s\"" % re.escape(sys.argv[1]),n):
        a,b,c,d=map(int,re.search(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",n).groups()); print((a+c)//2,(b+d)//2); break' "$1")
  if [ -n "$xy" ]; then tap $xy; else echo "missing: $1"; fi
  sleep 2
}
go() { adb shell am force-stop $P; adb shell monkey -p $P -c android.intent.category.LAUNCHER 1 >/dev/null; sleep 7; }
hold() { adb shell input swipe 170 430 170 430 1200; sleep 2; }
go; snap 01-home
t Library; snap 02-library
hold; snap 03-press-and-hold
go; t Library; t "New category"; snap 04-new-category
go; t Settings; snap 05-settings
t Theme; snap 06-setting-choice
go; tap 200 750; sleep 6; snap 07-reader
t Contents; snap 08-contents
adb shell input keyevent 4; sleep 2; t Type; snap 09-display
adb shell input keyevent 4; sleep 2; t Mark; snap 10-mark
t Done; t Search; adb shell input text the; sleep 4; snap 11-find-bar
adb shell input keyevent 111; sleep 1
adb shell uiautomator dump /sdcard/u.xml >/dev/null; n=$(adb shell cat /sdcard/u.xml | grep -o 'text="[0-9]* of [0-9]*"' | head -1 | cut -d'"' -f2); t "$n"; snap 12-search-results
go; tap 200 750; sleep 5; t More; snap 13-reader-menu
t "Document info"; snap 14-document-info
go; tap 200 750; sleep 5; t More; t "Text view"; snap 15-text-view
go; t Library; hold; t Delete; snap 16-delete-popup
t Delete; t Home; snap 17-empty

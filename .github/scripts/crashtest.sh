#!/bin/bash
# Runs on the emulator: open the app and a video, print crashes and screenshots to the log
APK=$(ls smarttubetv/build/outputs/apk/stfdroid/release/*x86.apk | head -1)
adb install -g "$APK" || exit 1
PKG=$(adb shell pm list packages | tr -d '\r' | grep -i smarttube | head -1 | cut -d: -f2)
echo "package $PKG"

shot() {
  adb exec-out screencap -p > "$1.png"
  convert "$1.png" -resize 960x540 -quality 55 "$1.jpg"
  echo "SHOT_BEGIN $1"; base64 -w 200 "$1.jpg"; echo "SHOT_END $1"
}
crashes() {
  echo "CRASH_BEGIN $1"
  adb shell dumpsys activity activities | grep -m3 -i ResumedActivity
  adb logcat -b crash -d | tail -80
  adb logcat -d | grep -E "FATAL|AndroidRuntime" | tail -60
  echo "CRASH_END $1"
}

adb logcat -c; adb logcat -b crash -c
adb shell monkey -p "$PKG" -c android.intent.category.LEANBACK_LAUNCHER 1
sleep 45
shot home; crashes home
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 3; shot row2
adb shell input keyevent KEYCODE_DPAD_LEFT; sleep 3; shot sidebar
adb shell uiautomator dump /sdcard/ui.xml; echo "UI_DUMP"; adb exec-out cat /sdcard/ui.xml | tr '>' '\n' | grep -E "utube_|browse_headers"
# the account button at the top of the sidebar
adb shell input keyevent KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP KEYCODE_DPAD_UP; sleep 2; shot account_focus
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 4; shot account; crashes account
adb shell input keyevent KEYCODE_BACK; sleep 2
# search results give video cards even when signed out
adb shell "am start -a android.intent.action.VIEW -d 'https://www.youtube.com/results?search_query=nature+documentary' $PKG"
sleep 30
shot cards; crashes cards
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 8; shot cards2
# rest on a card: it should grow into the player
sleep 22; shot auto_open; crashes auto_open
adb shell dumpsys activity activities | grep -m1 ResumedActivity
adb shell input keyevent KEYCODE_BACK KEYCODE_BACK; sleep 4
adb shell "am start -a android.intent.action.VIEW -d 'https://www.youtube.com/results?search_query=nature+documentary' $PKG"; sleep 20
adb shell input keyevent 22 22 22; sleep 6; shot cards_right
adb logcat -c; adb logcat -b crash -c
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ" "$PKG"
sleep 40
shot video
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 3
shot controls
# from the seek bar to the buttons, onto Subscribe, then down to the suggestions
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 1
adb shell input keyevent 21 21 21; sleep 1; shot pill_focus
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 3; shot suggestions
adb shell input keyevent 22 22; sleep 3; shot suggestions_right
adb shell input keyevent KEYCODE_DPAD_UP; sleep 2; shot back_up
# comments panel (sample comments, see fake_comments.py): play button, then 4 to the right
adb shell input keyevent KEYCODE_BACK; sleep 2
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 2
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 1
adb shell input keyevent 22 22 22 22 22; sleep 1; shot comments_button
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 5; shot comments
adb shell input keyevent KEYCODE_DPAD_DOWN KEYCODE_DPAD_DOWN; sleep 3; shot comments_down; crashes comments
adb shell input keyevent KEYCODE_BACK; sleep 2
# show the controls again, then move to the settings button at the end of the row
adb shell input keyevent KEYCODE_BACK; sleep 2
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 2
adb shell input keyevent 22 22 22 22 22 22 22 22; sleep 1; shot gear
adb shell input keyevent KEYCODE_DPAD_CENTER; sleep 4; shot settings; crashes video

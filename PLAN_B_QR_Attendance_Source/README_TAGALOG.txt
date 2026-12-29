PLAN B QR ATTENDANCE — ANDROID SOURCE PROJECT

KASAMA:
- Android Studio project (Kotlin)
- QR code generation with unique PLAN B member ID
- QR scanning
- Google Apps Script backend
- Google Sheets tabs: Members at Attendance
- Duplicate attendance prevention: isang attendance bawat member bawat araw

MAHALAGANG LIMITASYON:
Ito ay source project, hindi pa compiled APK. Kailangan itong i-connect sa sarili mong Google account/Sheet at i-build sa Android Studio. Huwag ibahagi ang Apps Script URL o Sheet access sa hindi pinagkakatiwalaan.

A. GOOGLE SHEETS + APPS SCRIPT
1. Gumawa ng bagong Google Sheet na pangalan ay PLAN B Attendance.
2. Sa URL ng sheet, kopyahin ang ID sa pagitan ng /d/ at /edit.
3. Buksan Extensions > Apps Script.
4. Palitan ang laman ng Code.gs gamit ang GoogleAppsScript.gs na kasama sa ZIP.
5. Palitan ang PASTE_GOOGLE_SHEET_ID_HERE ng Sheet ID.
6. Sa Project Settings, itakda ang Time zone sa Asia/Manila.
7. Pindutin ang Deploy > New deployment > Select type: Web app.
8. Execute as: Me. Who has access: Anyone.
9. Pindutin Deploy at i-authorize ang Google account.
10. Kopyahin ang Web app URL na nagtatapos sa /exec.

B. ANDROID STUDIO
1. I-install ang Android Studio sa Windows.
2. I-extract ang ZIP at piliin ang Open, pagkatapos piliin ang folder na PLAN_B_QR_Attendance.
3. Hintaying matapos ang Gradle Sync.
4. Buksan app/src/main/java/com/planb/attendance/MainActivity.kt.
5. Hanapin ang PASTE_YOUR_GOOGLE_APPS_SCRIPT_WEB_APP_URL_HERE at palitan ng /exec URL.
6. Piliin Build > Build Bundle(s) / APK(s) > Build APK(s).
7. Kapag successful, piliin ang locate sa notification para makita ang app-debug.apk.
8. Ilipat sa Android phone at i-install. Payagan ang camera permission.

PAALALA:
- Ang oras sa Google Sheets ay server-side Asia/Manila time.
- Mag-register muna ang bawat member sa app para makagawa ng sariling QR code.
- I-save/print ang QR image na lalabas pagkatapos ng successful registration.
- Ang kasalukuyang starter ay nagtatala ng isang attendance bawat araw; hindi pa nito hawak ang multiple sessions per day.
- Para sa production use, dagdagan pa ng admin login, access controls, member list/QR export, at mas mahigpit na authentication.

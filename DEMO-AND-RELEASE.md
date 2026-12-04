# ClassLock 0.5.1 — GitHub release & hackathon demo

## GitHub update

1. Save/export a backup of the current repository before replacing files.
2. Open the existing repository on GitHub → Code.
3. Upload the contents of this folder (not the enclosing ZIP) to the repository root. Ensure `.github/workflows/build-apk.yml`, `app/`, `settings.gradle`, and root `build.gradle` are included.
4. Commit with message: `Release ClassLock 0.5.1 — neon school theme`.
5. Open Actions and wait for `Build Android APK` to finish green. Download `ClassLock-APK` from the successful run.
6. Test this exact downloaded APK on the demo device before recording. GitHub Actions produces a debug APK for testing, not a Play Store release.

## Screen-recording plan (60–90 seconds)

- 0–8s: show ClassLock splash/home screen, student profile and blue/red/yellow theme.
- 8–20s: open Apps, select YouTube, Roblox, Facebook and Spotify; show protected Phone/SMS/Clock rows.
- 20–30s: show weekly schedule and an upcoming lesson.
- 30–45s: start a 60-second focus test; show the remaining timer and clear active-state banner.
- 45–58s: attempt to open one selected app (YouTube or Roblox) and show that ClassLock returns to the home screen. Do not show notifications or private accounts.
- 58–70s: open Phone/SMS/Clock to demonstrate they remain available (use emulator or test contacts only; do not place calls).
- 70–85s: show the timer ending and the selected app opening again.
- End card: `ClassLock 0.5.1 — локальное расписание · добровольный учебный режим · работа без постоянного интернета`.

## Recording checklist

- Use a clean emulator/device profile with fictional student information.
- Turn on Do Not Disturb, hide personal notifications, and close unrelated overlays.
- Use 1080p, portrait orientation, and keep taps deliberate.
- Record a separate clean take of the app screens without cursor/desktop clutter if possible.
- For the presentation, embed a 60–90 second MP4 and keep a live emulator demo as backup.
- State accurately that app blocking is implemented through an opt-in AccessibilityService that returns selected apps to Home; it is not OS-level package suspension and can be disabled by the device owner.

## Suggested spoken narration

«ClassLock — учебный режим для смартфона ученика. Ученик выбирает отвлекающие приложения, а расписание задаёт время уроков. Во время тестового режима выбранные приложения возвращаются на главный экран, а телефон, SMS и часы остаются доступны. По окончании таймера доступ восстанавливается. Основные правила расписания хранятся локально, поэтому для повседневной работы не требуется постоянное подключение к интернету».

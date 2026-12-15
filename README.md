# Simmer

Every task is a health bar. It starts full and green, drains as time passes, then
turns yellow, orange and red the longer you ignore it. The clock on each bar counts
up (days, hours, minutes) since you last did it. Press and hold a bar to mark it done.

Built for an ADHD brain: a list that shows *how long* you've left things alone,
instead of a static to-do list.

- Daily, weekly (optionally on a set weekday) and monthly tasks
- Bulletin board for one-off tasks, with history
- Pause everything (sick days, vacation) and reset all clocks
- Runs fully offline. Tasks are saved on the phone, no account needed
- Backup and restore from Settings
- Priority and morning/night tags, snooze, streaks and history, custom repeats
- Home screen widget, a done sound you can pick or upload, automatic backup file
- A little pot buddy who gets stressed as your tasks boil over

## Install on an Android phone

1. On your phone, open this repository's **Releases** page
   (`github.com/evil-mammoth/taskclock/releases`).
2. Under the release marked **Latest** (the stable version), tap **Simmer.apk**
   to download it. Releases marked **Pre-release** are test builds of the next version.
3. Open the downloaded file. If Android asks, allow your browser to
   **install unknown apps**, then go back and tap **Install**.
4. Open Simmer from your home screen.

To update later, install a newer APK the same way. It installs over the old one
and keeps your tasks. **Uninstalling deletes your tasks**, so copy a backup in
Settings first.

(Simmer was first called TaskClock. The repository and the app's internal id
still use that name, which keeps updates installing over older versions.)

## Versions

- **`main` is the stable app.** Right now that's v3. v2 (Simmer 2.0.38) stays on the Releases page as the previous stable version, and v1 (1.0.4) is there too.
- **Each big version is built on its own branch** and published as
  **pre-releases** named "(... test build)" until it's merged into `main`.
  v2 was built on `claude/project-thread-ypsp6v`, v3 on `claude/project-thread-ijhcbf`.
- **Version numbers:** the first number is the big version (1, 2, ...). The last
  number goes up with every build (2.0.13, 2.0.15, ...). It's the GitHub build
  number, which is why it can skip.
- **Every release has patch notes**, kept in `release-notes/`.
- **Old releases stay on the Releases page**, so you can always go back. Going
  back to an older version means uninstalling first, so copy a backup in
  Settings, uninstall, install the older APK, then restore the backup.

## How it's built

- `www/index.html` is the whole app (HTML, CSS and JavaScript, no build step).
- [Capacitor](https://capacitorjs.com) wraps it as an Android app (`android/`).
  Tasks are stored with `@capacitor/preferences` (Android app storage), with
  `localStorage` as a fast copy.
- `.github/workflows/android.yml` builds the APK on GitHub. Pushes to `main`
  publish a release, and pushes to the v3 branch publish a pre-release.
- `.github/workflows/release-notes.yml` copies the patch notes in
  `release-notes/` onto each release.
- `assets/` holds the icon source images (`npx @capacitor/assets generate --android`).
- `android/app/taskclock-debug.keystore` is a fixed debug signing key, so every
  build can update the installed app. It is not for Play Store releases.

To work on it locally (Node 24+, JDK 21, Android SDK):

```sh
npm ci
npx cap sync android
cd android && ./gradlew assembleDebug
```

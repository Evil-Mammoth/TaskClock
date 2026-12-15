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

## Install on an Android phone

1. On your phone, open this repository's **Releases** page
   (`github.com/evil-mammoth/taskclock/releases`).
2. Under the newest release, tap **Simmer.apk** to download it.
3. Open the downloaded file. If Android asks, allow your browser to
   **install unknown apps**, then go back and tap **Install**.
4. Open Simmer from your home screen.

To update later, install a newer APK the same way. It installs over the old one
and keeps your tasks. **Uninstalling deletes your tasks**, so copy a backup in
Settings first.

(Simmer was first called TaskClock. The repository and the app's internal id
still use that name, which keeps updates installing over older versions.)

## How it's built

- `www/index.html` is the whole app (HTML, CSS and JavaScript, no build step).
- [Capacitor](https://capacitorjs.com) wraps it as an Android app (`android/`).
  Tasks are stored with `@capacitor/preferences` (Android app storage), with
  `localStorage` as a fast copy.
- `.github/workflows/android.yml` builds the APK on GitHub. Pushes to `main`
  publish it on the Releases page.
- `assets/` holds the icon source images (`npx @capacitor/assets generate --android`).
- `android/app/taskclock-debug.keystore` is a fixed debug signing key, so every
  build can update the installed app. It is not for Play Store releases.

To work on it locally (Node 24+, JDK 21, Android SDK):

```sh
npm ci
npx cap sync android
cd android && ./gradlew assembleDebug
```

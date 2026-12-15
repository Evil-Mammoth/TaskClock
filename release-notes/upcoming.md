## Simmer v2 test build

### Test build: no widget
This build is to track down why installs hang. It's 2.0.24 with the **home screen widget taken out**. If this one installs and 2.0.24 doesn't, the widget is the problem.

### Changed since 2.0.22
- **Leaner install.** Removed the leftover notification add-on from the old boil-over alerts. It asked Android for alarm and start-at-boot permissions that Simmer no longer uses. This is an attempt to stop updates from hanging.

---
**To install:** swipe Simmer closed, then download **Simmer.apk** below on your Android phone, open it, and tap Update. Installing a newer version over an older one keeps your tasks.

# DSA Streak - 2x2 Android widget

A home-screen widget that shows your DSA streak, lets you tick off today with one tap,
and has a button that takes you straight to LeetCode. No Android Studio needed - GitHub
builds the APK for you.

```
+----------------------+
|       🔥 14          |
|     DAY STREAK       |
|  [MARK DONE] [LeetCode]  |
+----------------------+
```

## How it works

- **MARK DONE** - one tap marks today complete. The button turns green and the flame lights up.
  Tap it again the same day to undo a mistake.
- **Streak** - counts consecutive days. Miss a day and it drops back to 0 on its own.
- **LeetCode** - opens the LeetCode problem set. If you have the LeetCode app installed it
  opens the app, otherwise your browser.
- Everything is stored on the phone. No account, no internet, no permissions beyond boot.

## Getting the APK

1. Create a new **public** repo on GitHub (public = free Actions minutes).
2. From this folder:

```bash
git init && git add -A && git commit -m "DSA streak widget" && git branch -M main
```

```bash
git remote add origin https://github.com/YOUR-USERNAME/dsa-streak.git && git push -u origin main
```

3. Open the repo's **Actions** tab. The "Build APK" job runs automatically and takes ~3 minutes.
4. When it's green, go to the repo's **Releases** page (right-hand sidebar) - there'll be a
   release called `latest` with `dsa-streak.apk` attached.
5. **On your phone**, open that releases page and tap `dsa-streak.apk` to download it.
   Android will ask you to allow installs from your browser - allow it, then tap Install.

## Adding the widget

Long-press an empty spot on your home screen → **Widgets** → scroll to **DSA Streak** →
drag the 2x2 widget onto the screen.

Opening the app itself shows current streak, longest streak, total days, and a reset button.

## Tweaks

| What | Where |
|---|---|
| Where the LeetCode button goes | `LEETCODE_URL` in `app/src/main/java/com/harsh/dsastreak/StreakWidget.java` |
| Colours | `app/src/main/res/drawable/bg_*.xml` |
| Button labels / layout | `app/src/main/res/layout/widget_2x2.xml` |

Push any change to `main` and Actions rebuilds the APK. Reinstall it over the top - your
streak survives because it's stored separately from the app code.

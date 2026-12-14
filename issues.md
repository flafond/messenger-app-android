# Known issues

## 1. Restore crashes on Android 6 (API 23): `List.sort` needs API 24

- **Where:** `app/src/main/java/org/mesibo/messenger/BackupRestore.java:174`, in `listBackups()`
- **Found by:** `lintDebug` (run with JDK 21), error `NewApi`. It is the only lint error, so it fails `lintDebug` and `build`.
- **Status:** open, not fixed yet on purpose

```java
list.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
```

`List.sort` is a Java 8 default method that Android added in API 24. The app's `minSdk` is 23 (it comes from mesibo's remote build script), and the build does not enable core library desugaring. On an Android 6 device the call throws `NoSuchMethodError`.

**When it happens:** the user opens the chat list menu, chooses **Backup & Restore**, then **Restore**. `chooseRestore()` calls `listBackups()`, which crashes the app. The missing method fails on the call itself, even for an empty list, so Restore crashes whenever the backup folder exists. The method skips the sort only if the folder can't be created or read.

**Proposed fix:** use `Collections.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));`. It behaves the same and is available on all API levels. Another option is to enable core library desugaring, but that is a larger change for one call.

**Test idea:** an Espresso test on an API 23 emulator that opens Backup & Restore and then Restore, with a backup file present. It should crash before the fix and pass after it.

# Device Monitor (CPU Monitor PRO)

Android utility for estimated device RAM usage, internal storage, battery metrics, available logical processors and recent app usage.

App usage requires user-granted Usage Access. This is not a real-time process list or CPU-utilization measurement. Data stays on the device; there is no network permission. Build with Gradle 8.9, Java 17 and Android SDK 35 (`gradle :app:assembleDebug`), or use the GitHub Actions build artifact.

## Checks before release
- Test permission granted/denied and revoked while the application is open.
- Test 1/3/10-second refresh intervals, search, sorting and all themes.
- Verify memory and battery readings across Android versions and screen sizes.

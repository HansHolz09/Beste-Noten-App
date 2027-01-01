English | [Deutsch](README.md)
___
<div align="center">
  <a href="https://hansholz09.github.io/Beste-Noten-App" target="_blank">
    <img width="140" src="composeApp/src/commonMain/composeResources/drawable/logo.png">
  </a>
  <h1>Beste-Noten-App</h1>
</div>

This cross-platform client for beste.schule makes everyday school life more organized and is a simpler, more beautiful, and faster alternative to the official beste.schule app. The app is developed independently of beste.schule.

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=dev.hansholz.bestenotenapp"><img src="badges/Google_Play_Badge_EN.svg" height="48" alt="Google Play"></a>&nbsp;&nbsp;&nbsp;
  <a href="https://apps.apple.com/de/app/beste-noten-app/id6816709897?l=en-US"><img src="badges/App_Store_Badge_EN.svg" height="48" alt="App Store"></a>&nbsp;&nbsp;&nbsp;
  <a href="https://github.com/HansHolz09/Beste-Noten-App/releases"><img src="badges/GitHub_Releases_Badge.svg" height="48" alt="GitHub Releases"></a>&nbsp;&nbsp;&nbsp;
  <a href="https://hansholz09.github.io/Beste-Noten-App"><img src="badges/Web_Version_Badge_EN.svg" height="48" alt="Web Version"></a>
</p>

## Features
- Direct login with username/email and password, including two-factor authentication, with alternative login via personal access token or browser
- Demo account to try out the app, customizable by long-pressing or right-clicking (e.g. grade level and federal state)
- Home page with freely arrangeable cards for daily overview, current grades, and annual progress, plus greetings based on grades and timetable
- Simple grade overview with the option to view grade history, configurable average calculation, and overall average
- Abitur calculator for upper secondary school with forecast, target calculator, and points planning (complete rules for Gymnasium schools in Saxony, simplified for other school types and federal states)
- Mark grades as read when using a guardian account
- Grade charts with overall average for comparing different school years
- Clear timetable view with substitute teacher schedule changes, absence entries, and current daily notes
- Alternative block view for the timetable (automatically enabled in upper secondary school) with automatic filtering of unnecessary lessons
- Digital homework planner with customizable entry types and colors, movable entries, and optional Google Calendar synchronization with multiple reminders per entry
- Overview of current subjects and teachers with their abbreviations
- Integrated beste.schule website for all other features, signed in automatically and optionally adapted to the app design, with direct links on the home page
- Annual information on half-year periods, holidays and remaining school days, as well as absence statistics including a heatmap of attendance by lesson
- Dialogs for viewing lesson times as well as account and school data
- Direct support for changing the school year
- Import/export of app settings, homework entry types, grade weightings, and the Abitur calculator as well as grades with the option to view them later without a beste.schule account
- Optional synchronization of app settings, grade weightings, entry types and the Abitur calculator between multiple devices via Google Drive
- Full offline mode thanks to caching with automatic switching during server outages
- Adaptive Material 3 Expressive design on all platforms and screen sizes, from phones and foldables such as the iPhone Duo to desktops, with dynamically generated background images
- Native controls with Liquid Glass on iOS/iPadOS 26+
- Beautiful animations and transitions
- Immersive haptic feedback on supported devices
- Support for accessibility features such as VoiceOver and TalkBack
- Notifications for new grades with a customizable check interval for Android and iOS/iPadOS (on iOS/iPadOS, the system determines when checks actually run)
- Notifications for timetable changes such as cancellations, substitutions, and room changes on Android
- Quick access to grades, timetable, and the beste.schule website from the app icon on Android and iOS/iPadOS
- Optional biometric authentication on every app launch for Android, iOS/iPadOS, and supported desktop devices
- Native desktop apps (including via GraalVM) with platform-specific context menus
- Available in German and English
- Many more customization options
- and more...


## Platforms/Screenshots

<details>
    <summary>Android</summary>
    <img src="screenshots/android_phone.png" height="500"/>
    <img src="screenshots/android_tablet.png" height="500"/>
</details>

<details>
    <summary>iOS/iPadOS</summary>
    <img src="screenshots/ios.png" height="500"/>
    <img src="screenshots/ipados.png" height="500"/>
</details>

<details>
    <summary>macOS</summary>
    <img src="screenshots/macos.png" height="500"/>
</details>

<details>
    <summary>Windows</summary>
    <img src="screenshots/windows.png" height="500"/>
</details>

<details>
    <summary>Linux</summary>
    <img src="screenshots/linux.png" height="500"/>
</details>

<details>
    <summary>Web</summary>
    <img src="screenshots/web.png" height="500"/>
</details>

<details>
    <summary>Additional screenshots</summary>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/home.webp"><img src="screenshots/gallery/home.webp" width="280" alt="School day at a glance"></a><br><sub>School day at a glance</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/years.webp"><img src="screenshots/gallery/years.webp" width="280" alt="Compare school years"></a><br><sub>Compare school years</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/week.webp"><img src="screenshots/gallery/week.webp" width="280" alt="Week in blocks"></a><br><sub>Week in blocks</sub></td>
</tr></table>

<strong>Grades and averages</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/guardian.webp"><img src="screenshots/gallery/guardian.webp" width="280" alt="Unread grades in the guardian account"></a><br><sub>Unread grades in the guardian account</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/subjects.webp"><img src="screenshots/gallery/subjects.webp" width="280" alt="By subject"></a><br><sub>By subject</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/weight.webp"><img src="screenshots/gallery/weight.webp" width="280" alt="Biology weighting"></a><br><sub>Biology weighting</sub></td>
</tr></table>

<strong>Abitur calculator</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/abi.webp"><img src="screenshots/gallery/abi.webp" width="280" alt="Forecast"></a><br><sub>Forecast</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/plan.webp"><img src="screenshots/gallery/plan.webp" width="280" alt="Plan points"></a><br><sub>Plan points</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/target.webp"><img src="screenshots/gallery/target.webp" width="280" alt="Target calculator"></a><br><sub>Target calculator</sub></td>
</tr></table>

<strong>Lessons and daily notes</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/lesson.webp"><img src="screenshots/gallery/lesson.webp" width="280" alt="Chemistry test and assignment"></a><br><sub>Chemistry test and assignment</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/cancelled.webp"><img src="screenshots/gallery/cancelled.webp" width="280" alt="Canceled lesson"></a><br><sub>Canceled lesson</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/note.webp"><img src="screenshots/gallery/note.webp" width="280" alt="Thursday note"></a><br><sub>Thursday note</sub></td>
</tr></table>

<strong>Assignments and reminders</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/edit.webp"><img src="screenshots/gallery/edit.webp" width="280" alt="Edit homework"></a><br><sub>Edit homework</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/types.webp"><img src="screenshots/gallery/types.webp" width="280" alt="Types and colors"></a><br><sub>Types and colors</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/move.webp"><img src="screenshots/gallery/move.webp" width="280" alt="Move an assignment"></a><br><sub>Move an assignment</sub></td>
</tr></table>

<strong>School and attendance</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/teachers.webp"><img src="screenshots/gallery/teachers.webp" width="280" alt="Subjects and teachers"></a><br><sub>Subjects and teachers</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/stats.webp"><img src="screenshots/gallery/stats.webp" width="280" alt="Terms and holidays"></a><br><sub>Terms and holidays</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/heatmap.webp"><img src="screenshots/gallery/heatmap.webp" width="280" alt="Attendance by period"></a><br><sub>Attendance by period</sub></td>
</tr></table>

<strong>Settings and data</strong>

<table><tr>
<td width="33%" align="center"><a href="screenshots/gallery/appearance.webp"><img src="screenshots/gallery/appearance.webp" width="280" alt="Appearance"></a><br><sub>Appearance</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/export.webp"><img src="screenshots/gallery/export.webp" width="280" alt="Choose export data"></a><br><sub>Choose export data</sub></td>
<td width="33%" align="center"><a href="screenshots/gallery/sync.webp"><img src="screenshots/gallery/sync.webp" width="280" alt="Select sync categories"></a><br><sub>Select sync categories</sub></td>
</tr></table>

</details>


## Libraries and Plugins Used
- [Ktor Client](https://github.com/ktorio/ktor) - Apache 2.0 - Access to the beste.schule API
- [Kotlin Multiplatform OIDC](https://github.com/kalinjul/kotlin-multiplatform-oidc) - Apache 2.0 - OpenID Connect support for authentication via beste.schule
- [KSafe](https://github.com/ioannisa/KSafe) - Apache 2.0 - Saving settings and login details
- [KoalaPlot Core](https://github.com/koalaplot/koalaplot-core) - MIT - Chart library
- [Jetlime](https://github.com/pushpalroy/Jetlime) - MIT - Timeline components for class overview
- [Haze](https://github.com/chrisbanes/haze) - Apache 2.0 - Background blur effects
- [ColorPicker Compose](https://github.com/skydoves/colorpicker-compose) - Apache 2.0 - Entry type color picker dialog
- [MaterialKolor](https://github.com/jordond/MaterialKolor) - MIT - Animated color transitions
- [Platform-Tools](https://github.com/kdroidFilter/Platform-Tools) - MIT - Reactive detection of light/dark mode
- [animate-compose](https://github.com/NomanR/animate-compose) - Apache 2.0 - Animation components
- [ConfettiKit](https://github.com/vinceglb/confettikit) - MIT - Confetti animations (Easter eggs)
- [Compose Sonner](https://github.com/dokar3/compose-sonner) - Apache 2.0 - Toast component
- [AboutLibraries](https://github.com/mikepenz/AboutLibraries) - Apache 2.0 - Component for displaying the libraries used
- [multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer) - Apache 2.0 - Displaying Markdown text for the in-app updater
- [Capturable](https://github.com/jmseb3/Capturable) - MIT - Basis for the now locally implemented feature for sharing/saving Composables as images
- [FileKit](https://github.com/vinceglb/FileKit) - MIT - File dialogs for import/export
- [multihaptic](https://github.com/xfqwdsj/multihaptic) - MIT - Highly customizable haptic feedback
- [Advanced MenuBar for Compose Desktop](https://github.com/HansHolz09/Advanced-MenuBar) - Apache 2.0 - German macOS menu bar with more options
- [Nucleus](https://github.com/NucleusFramework/Nucleus) - MIT - Creating optimized Tao windows and app installers, detecting system colors, and providing the WebView on desktop targets
- [Oracle GraalVM](https://www.oracle.com/de/developer/graalvm-developers/) - [GFTC](https://www.oracle.com/downloads/licenses/graal-free-license.html) - Compiling desktop apps to native code
- [Ktlint Gradle](https://github.com/JLLeitschuh/ktlint-gradle) - MIT - Wrapper plugin for [ktlint](https://github.com/pinterest/ktlint)
- [gradle-buildconfig-plugin](https://github.com/gmazzo/gradle-buildconfig-plugin) - Apache 2.0 - Automatic generation of BuildConfig class for app version


## Building/Running the App

1. Clone the source code
2. Open it with [Android Studio](https://developer.android.com/studio) or [IntelliJ IDEA](https://www.jetbrains.com/idea/download)
3. To build or run the iOS/iPadOS app, open `/iosApp` in Xcode (macOS only)
4. Run any of the following configurations in Android Studio/IntelliJ IDEA:
    - Run Desktop App / `./gradlew run`
    - Run Web App / `./gradlew wasmJsBrowserDevelopmentRun`
    - Run Android App
    - Package Release as DMG / `./gradlew packageReleaseDmg` / `./gradlew packageGraalvmDmg` (macOS only)
    - Package Release as EXE / `./gradlew packageReleaseNsis` / `./gradlew packageGraalvmNsis` (Windows only)
    - Package Release as DEB / `./gradlew packageReleaseDeb` / `./gradlew packageGraalvmDeb` (Linux only)
    - Package Web App / `./gradlew wasmJsBrowserDistribution`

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
- Direct login with username/email and password, including two-factor authentication, with alternative login via private access token or browser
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
- [Nucleus](https://github.com/NucleusFramework/Nucleus) - MIT - Creating optimized Tao windows and app installers, detecting system colors and the WebView on desktop targets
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

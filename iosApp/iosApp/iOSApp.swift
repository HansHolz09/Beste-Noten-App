import ComposeApp
import OSLog
import SwiftUI
import UIKit
import UserNotifications

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor private var appDelegate: AppDelegate
    @Environment(\.scenePhase) private var scenePhase
    init() {
        alignPreferredLanguage()
        let logger = Logger(subsystem: Bundle.main.bundleIdentifier ?? "dev.hansholz.bestenotenapp", category: "GradeNotifications")
        GradeNotificationsKt.ensureIosNotificationsInitialized { message in
            logger.error("\(message, privacy: .public)")
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView().onAppear { MetalWarmup.start() }
        }
        .onChange(of: scenePhase) { phase in
            if phase == .active {
                GradeNotificationsKt.onIosNotificationsForegrounded()
            } else if phase == .background {
                GradeNotificationsKt.onIosNotificationsBackgrounded()
            }
        }
    }
}

// Compose only checks the first preferred language, while iOS uses the first supported one
private func alignPreferredLanguage() {
    guard let language = Bundle.main.preferredLocalizations.first else { return }
    var arguments = UserDefaults.standard.volatileDomain(forName: UserDefaults.argumentDomain)
    arguments["AppleLanguages"] = [language]
    UserDefaults.standard.setVolatileDomain(arguments, forName: UserDefaults.argumentDomain)
}

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        if let route = response.notification.request.content.userInfo["route"] as? String {
            AppShortcutsKt.openAppNotification(route: route)
        }
        completionHandler()
    }

    func application(
        _ application: UIApplication,
        configurationForConnecting connectingSceneSession: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        if let shortcutItem = options.shortcutItem {
            AppShortcutsKt.openAppShortcut(route: shortcutItem.type)
        }
        let configuration = UISceneConfiguration(name: nil, sessionRole: connectingSceneSession.role)
        configuration.delegateClass = SceneDelegate.self
        return configuration
    }
}

final class SceneDelegate: NSObject, UIWindowSceneDelegate {
    func windowScene(
        _ windowScene: UIWindowScene,
        performActionFor shortcutItem: UIApplicationShortcutItem,
        completionHandler: @escaping (Bool) -> Void
    ) {
        AppShortcutsKt.openAppShortcut(route: shortcutItem.type)
        completionHandler(true)
    }
}

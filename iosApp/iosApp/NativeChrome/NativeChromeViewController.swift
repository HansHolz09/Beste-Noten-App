import ComposeApp
import CoreText
import SwiftUI
import UIKit

final class NativeChromeViewController: UIViewController, UISplitViewControllerDelegate, UITabBarDelegate, UIGestureRecognizerDelegate {
    private let splitController = UISplitViewController(style: .doubleColumn)
    private let tabBar = UITabBar()
    private lazy var navigationTitleView = NavigationTitleView(font: registerComposeTitleFont())
    private lazy var offlineItem: UIBarButtonItem = {
        let item = UIBarButtonItem(
            image: UIImage(named: "material-cloud-off")?.withRenderingMode(.alwaysTemplate),
            style: .plain,
            target: nil,
            action: nil
        )
        item.isEnabled = false
        item.accessibilityLabel = String(localized: "offline")
        return item
    }()
    private lazy var topBarActionItem: UIBarButtonItem = {
        let item = UIBarButtonItem(
            title: nil,
            style: .plain,
            target: self,
            action: #selector(topBarActionTapped)
        )
        let attributes: [NSAttributedString.Key: Any] = [.font: nativeBodyFont(ofSize: 17)]
        item.setTitleTextAttributes(attributes, for: .normal)
        item.setTitleTextAttributes(attributes, for: .highlighted)
        return item
    }()
    private lazy var composeBackItem: UIBarButtonItem = {
        let item = UIBarButtonItem(
            image: UIImage(systemName: "chevron.backward"),
            style: .plain,
            target: self,
            action: #selector(composeBackTapped)
        )
        item.accessibilityLabel = String(localized: "back")
        return item
    }()
    private lazy var composeBackGesture = UIScreenEdgePanGestureRecognizer(
        target: self,
        action: #selector(handleComposeBackGesture(_:))
    )
    private lazy var trackpadBackGesture: UIPanGestureRecognizer = {
        let gesture = UIPanGestureRecognizer(target: self, action: #selector(handleTrackpadBackGesture(_:)))
        gesture.allowedScrollTypesMask = .continuous
        gesture.allowedTouchTypes = []
        gesture.delegate = self
        return gesture
    }()
    private lazy var sidebarRevealGesture = UIScreenEdgePanGestureRecognizer(
        target: self,
        action: #selector(handleSidebarRevealGesture(_:))
    )
    private lazy var sidebarToggleItem: UIBarButtonItem = {
        let item = UIBarButtonItem(
            image: UIImage(systemName: "sidebar.left"),
            style: .plain,
            target: self,
            action: #selector(toggleAppSidebar)
        )
        item.accessibilityLabel = String(localized: "sidebar")
        return item
    }()
    private var composeController: UIViewController!
    private var contentHostController: ComposeScrollHostViewController!
    private var contentNavigationController: UINavigationController!
    private var sidebarController: UIViewController!
    private var easterEggOverlayController: UIViewController!
    private var bridge: NativeComponentBridge!
    private var selectedSection: AppSection = .home
    private var displaysMainContent = false
    private var displaysOpenedGrades = false
    private var usesSidebar = false
    private var hasRefreshedSidebarPresentation = false
    private var isSidebarCollapsed = false
    private var canNavigateBack = false
    private var isDarkTheme = false
    private var usesSystemAppearance = true
    private var bottomTabsVisible = false
    private var displaysWebsite = false
    private var bottomTabsAnimationGeneration = 0
    private var isChromeUpdateScheduled = false
    private var storeUpdateBannerBottomConstraint: NSLayoutConstraint?
    private lazy var primaryTabsContent = PrimaryTabsPaletteContentView(
        font: nativeBodyFont(ofSize: 17),
        updateLayout: { [weak self] in
            self?.layoutPrimaryTabs()
        },
        selectionChanged: { [weak self] index in
            self?.bridge.selectPrimaryTab(index: Int32(index)) ?? false
        }
    )
    private var primaryTabsVisible = false
    private var sectionTabsController: UIViewController?
    @available(iOS 18.0, *)
    private var sectionTabs: SectionTabBarController? {
        sectionTabsController as? SectionTabBarController
    }
    private let sectionTabsHost = SectionTabBarHostView()
    private var isWebsiteAvailable = false
    private var isOffline = false
    private var displaysTopBarAction = false
    private var pendingLeftRemoval = false
    private var pendingBarUpdate: DispatchWorkItem?
    private var sectionTabSections: [AppSection] {
        [.home, .grades, .timetable] + (isWebsiteAvailable ? [.website] : []) + [.settings]
    }
    private var usesSectionTabs: Bool {
        guard #available(iOS 27.1, *), UIDevice.current.userInterfaceIdiom == .phone else { return false }
        return traitCollection.verticalBarEdge != .unspecified ||
            (traitCollection.horizontalSizeClass == .regular && traitCollection.verticalSizeClass == .regular)
    }
    private var primaryTabsAnimator: UIViewPropertyAnimator?
    private var primaryTabsUsesComposeProgress = false

    init() {
        super.init(nibName: nil, bundle: nil)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        registerBundledFont(named: "Sniglet-Regular", resource: "Sniglet-Regular")
        view.tintColor = .appYellow
        configureBridge()
        configureSplitView()
        configureTabBar()
        configureStoreUpdateBanner()
        configureEasterEggOverlay()
        updateLayout(for: traitCollection, animated: false)
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        layoutPrimaryTabs()
        updateComposeInsets()
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        view.window?.tintColor = .appYellow
        bridge.systemAppearanceChanged(isDark: currentSystemIsDark)
        applyTheme(isDark: isDarkTheme, usesSystemAppearance: usesSystemAppearance)
        refreshSidebarPresentationIfNeeded()
    }

    private func refreshSidebarPresentationIfNeeded() {
        guard view.window != nil, !hasRefreshedSidebarPresentation else { return }
        DispatchQueue.main.async { [weak self] in
            guard let self, !self.hasRefreshedSidebarPresentation, self.usesSidebar,
                  self.splitController.displayMode == .oneBesideSecondary else { return }
            self.hasRefreshedSidebarPresentation = true
            UIView.performWithoutAnimation {
                self.splitController.hide(.primary)
                self.splitController.view.layoutIfNeeded()
                self.splitController.show(.primary)
                self.splitController.view.layoutIfNeeded()
            }
        }
    }

    override func traitCollectionDidChange(_ previousTraitCollection: UITraitCollection?) {
        super.traitCollectionDidChange(previousTraitCollection)
        bridge?.systemAppearanceChanged(isDark: currentSystemIsDark)
        updateLayout(for: traitCollection, animated: true)
    }

    private var currentSystemIsDark: Bool {
        UIScreen.main.traitCollection.userInterfaceStyle == .dark
    }

    private func configureBridge() {
        bridge = NativeComponentBridge()
        bridge.systemAppearanceChanged(isDark: currentSystemIsDark)
        bridge.setDropdownButtonFactory { DropdownMenuButton(type: .system) }
        bridge.setWebsiteAvailabilityCallback { [weak self] available in
            DispatchQueue.main.async { self?.setWebsiteAvailable(available.boolValue) }
        }
        bridge.setInfoPopoverCallback { [weak self] text, anchor in
            self?.showInfoPopover(text, anchor: anchor?.cgRectValue)
        }
        bridge.setTopBarActionCallback { [weak self] title, description in
            DispatchQueue.main.async {
                guard let self else { return }
                if let title {
                    self.topBarActionItem.title = title
                    self.topBarActionItem.accessibilityLabel = "\(description): \(title)"
                }
                self.displaysTopBarAction = title != nil
                self.scheduleChromeUpdate()
            }
        }
        bridge.setStickyHeaderColorCallback { [weak self] argb, isDark in
            let value = UInt32(bitPattern: argb.int32Value)
            let color = UIColor(
                red: CGFloat((value >> 16) & 0xFF) / 255,
                green: CGFloat((value >> 8) & 0xFF) / 255,
                blue: CGFloat(value & 0xFF) / 255,
                alpha: 1
            )
            DispatchQueue.main.async {
                self?.primaryTabsContent.setReducedTransparencyColor(color, isDark: isDark.boolValue)
            }
        }
        bridge.setCallbacks(
            onRootDestinationChanged: { [weak self] route in
                DispatchQueue.main.async { self?.setRootDestination(route) }
            },
            onFragmentDestinationChanged: { [weak self] route in
                DispatchQueue.main.async { self?.setFragmentDestination(route) }
            },
            onCanNavigateBackChanged: { [weak self] canNavigateBack in
                DispatchQueue.main.async { self?.setCanNavigateBack(canNavigateBack.boolValue) }
            },
            onThemeChanged: { [weak self] isDark, usesSystemAppearance in
                DispatchQueue.main.async {
                    self?.applyTheme(
                        isDark: isDark.boolValue,
                        usesSystemAppearance: usesSystemAppearance.boolValue
                    )
                }
            },
            onPrimaryTabsChanged: { [weak self] labels, selectedIndex, visible in
                DispatchQueue.main.async {
                    self?.updatePrimaryTabs(
                        labels: labels,
                        selectedIndex: selectedIndex.intValue,
                        visible: visible.boolValue
                    )
                }
            },
            onPrimaryTabsVisibilityChanged: { [weak self] progress in
                DispatchQueue.main.async {
                    self?.updatePrimaryTabsVisibility(CGFloat(progress.doubleValue))
                }
            },
            onOfflineStatusChanged: { [weak self] offline in
                DispatchQueue.main.async {
                    guard let self else { return }
                    self.isOffline = offline.boolValue
                    if let title = self.navigationTitleView.accessibilityLabel {
                        self.updateNavigationTitle(title)
                    }
                    self.scheduleChromeUpdate()
                }
            }
        )
    }

    private func updateRightBarButtonItems(animated: Bool) {
        let items = (isOffline ? [offlineItem] : []) + (displaysTopBarAction ? [topBarActionItem] : [])
        let item = contentHostController.navigationItem
        guard item.rightBarButtonItems ?? [] != items else { return }
        item.setRightBarButtonItems(items, animated: animated)
    }

    @objc private func topBarActionTapped() {
        bridge.performTopBarAction()
    }

    private func showInfoPopover(_ text: String, anchor: CGRect?) {
        guard #available(iOS 26.0, *), presentedViewController == nil else { return }
        let info = UIViewController()
        info.modalPresentationStyle = .popover
        guard let popover = info.popoverPresentationController else { return }
        popover.delegate = self
        if let anchor {
            popover.permittedArrowDirections = .down
            popover.sourceView = view
            popover.sourceRect = view.convert(anchor, from: view.window)
        } else {
            popover.permittedArrowDirections = .up
            popover.sourceItem = topBarActionItem
        }

        let label = UILabel()
        label.font = UIFontMetrics(forTextStyle: .body).scaledFont(for: nativeBodyFont(ofSize: 17))
        label.numberOfLines = 0
        label.text = text
        label.translatesAutoresizingMaskIntoConstraints = false
        info.view.addSubview(label)
        let guide = info.view.safeAreaLayoutGuide
        NSLayoutConstraint.activate([
            label.leadingAnchor.constraint(equalTo: guide.leadingAnchor, constant: 18),
            label.trailingAnchor.constraint(equalTo: guide.trailingAnchor, constant: -18),
            label.topAnchor.constraint(equalTo: guide.topAnchor, constant: 14),
            label.bottomAnchor.constraint(equalTo: guide.bottomAnchor, constant: -14),
        ])
        let width = min(300, view.safeAreaLayoutGuide.layoutFrame.width - 44)
        let size = label.sizeThatFits(CGSize(width: width - 36, height: .greatestFiniteMagnitude))
        info.preferredContentSize = CGSize(width: width, height: ceil(size.height) + 28)
        present(info, animated: true)
    }

    private func configureSplitView() {
        composeController = MainViewControllerKt.mainViewController(nativeBridge: bridge)
        contentHostController = ComposeScrollHostViewController(contentController: composeController)
        contentHostController.safeAreaInsetsChanged = { [weak self] in
            self?.view.setNeedsLayout()
        }
        composeController.view.tintColor = .appYellow
        contentHostController.view.tintColor = .appYellow
        contentHostController.extendedLayoutIncludesOpaqueBars = true
        contentHostController.edgesForExtendedLayout = .all

        contentNavigationController = UINavigationController(rootViewController: contentHostController)
        contentNavigationController.view.backgroundColor = .clear
        contentNavigationController.navigationBar.isTranslucent = true
        contentNavigationController.navigationBar.prefersLargeTitles = false
        contentNavigationController.navigationBar.titleTextAttributes = [.font: registerComposeTitleFont()]
        navigationTitleView.navigationController = contentNavigationController
        if #available(iOS 27.2, *) {
            contentHostController.navigationItem.titleAlignment = .center
        }
        contentHostController.navigationItem.titleView = navigationTitleView
        composeBackGesture.edges = .left
        composeBackGesture.cancelsTouchesInView = false
        composeController.view.addGestureRecognizer(composeBackGesture)
        sidebarRevealGesture.edges = .left
        sidebarRevealGesture.cancelsTouchesInView = false
        sidebarRevealGesture.delegate = self

        sidebarController = SidebarContainerViewController(
            contentController: SidebarViewControllerKt.sidebarViewController(nativeBridge: bridge),
            topInsetChanged: { [weak bridge] inset in
                bridge?.sidebarTopInsetChanged(points: inset)
            }
        )

        splitController.setViewController(contentNavigationController, for: .secondary)
        splitController.preferredSplitBehavior = .tile
        splitController.delegate = self
        splitController.preferredPrimaryColumnWidthFraction = 0.28
        splitController.minimumPrimaryColumnWidth = 260
        splitController.maximumPrimaryColumnWidth = 360
        splitController.presentsWithGesture = false
        splitController.displayModeButtonVisibility = .never
        splitController.view.backgroundColor = .clear
        contentHostController.view.addGestureRecognizer(sidebarRevealGesture)
        view.addGestureRecognizer(trackpadBackGesture)

        addChild(splitController)
        view.addSubview(splitController.view)
        splitController.view.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            splitController.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            splitController.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            splitController.view.topAnchor.constraint(equalTo: view.topAnchor),
            splitController.view.bottomAnchor.constraint(equalTo: view.bottomAnchor),
        ])
        splitController.didMove(toParent: self)
        primaryTabsContent.isHidden = true
        primaryTabsContent.alpha = 0
    }

    private func configureTabBar() {
        tabBar.delegate = self
        tabBar.tintColor = .appYellow
        tabBar.isHidden = true
        tabBar.translatesAutoresizingMaskIntoConstraints = false
        let tabSections: [AppSection] = [.home, .settings]
        let tabTitleAttributes: [NSAttributedString.Key: Any] = [
            .font: nativeBodyFont(ofSize: 12),
        ]
        tabBar.items = tabSections.map { section in
            let image = UIImage(named: section.imageName)?.withRenderingMode(.alwaysTemplate)
            let tag = AppSection.allCases.firstIndex(of: section) ?? 0
            let item = UITabBarItem(title: section.title, image: image, tag: tag)
            item.setTitleTextAttributes(tabTitleAttributes, for: .normal)
            item.setTitleTextAttributes(tabTitleAttributes, for: .selected)
            return item
        }
        tabBar.selectedItem = tabBar.items?.first
        view.addSubview(tabBar)
        NSLayoutConstraint.activate([
            tabBar.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            tabBar.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            tabBar.bottomAnchor.constraint(equalTo: view.bottomAnchor),
        ])
    }

    private func configureStoreUpdateBanner() {
        guard #available(iOS 26.0, *) else { return }
        let bannerController = UIHostingController(rootView: StoreUpdateBanner { [weak self] in
            self?.bridge.performClickHaptic()
        })
        bannerController.sizingOptions = .intrinsicContentSize
        bannerController.view.backgroundColor = .clear
        addChild(bannerController)
        view.addSubview(bannerController.view)
        bannerController.view.translatesAutoresizingMaskIntoConstraints = false
        let bottomConstraint = bannerController.view.bottomAnchor.constraint(equalTo: view.safeAreaLayoutGuide.bottomAnchor)
        storeUpdateBannerBottomConstraint = bottomConstraint
        NSLayoutConstraint.activate([
            bannerController.view.centerXAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerXAnchor),
            bannerController.view.leadingAnchor.constraint(greaterThanOrEqualTo: view.safeAreaLayoutGuide.leadingAnchor, constant: 16),
            bottomConstraint,
        ])
        bannerController.didMove(toParent: self)
    }

    private func configureEasterEggOverlay() {
        easterEggOverlayController = EasterEggOverlayViewControllerKt.easterEggOverlayViewController(nativeBridge: bridge)
        addChild(easterEggOverlayController)
        view.addSubview(easterEggOverlayController.view)
        easterEggOverlayController.view.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            easterEggOverlayController.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            easterEggOverlayController.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            easterEggOverlayController.view.topAnchor.constraint(equalTo: view.topAnchor),
            easterEggOverlayController.view.bottomAnchor.constraint(equalTo: view.bottomAnchor),
        ])
        easterEggOverlayController.didMove(toParent: self)
    }

    private func updateLayout(for traits: UITraitCollection, animated: Bool) {
        usesSidebar = UIDevice.current.userInterfaceIdiom == .pad && traits.horizontalSizeClass == .regular
        if #available(iOS 18.0, *), usesSectionTabs, sectionTabsController == nil {
            configureSectionTabs()
        }
        updateChrome(animated: animated)
    }

    @available(iOS 27.1, *)
    override var childForPreferredVerticalBarBehavior: UIViewController? {
        sectionTabsController
    }

    @available(iOS 18.0, *)
    private func configureSectionTabs() {
        let controller = SectionTabBarController(
            sections: sectionTabSections,
            font: nativeBodyFont(ofSize: 12),
            sectionSelected: { [weak self] section in
                self?.select(section)
            },
            contentInsetsChanged: { [weak self] in
                self?.view.setNeedsLayout()
            }
        )
        controller.tabBar.tintColor = .appYellow
        controller.overrideUserInterfaceStyle = overrideUserInterfaceStyle
        controller.isTabBarHidden = true
        controller.select(selectedSection)
        sectionTabsController = controller
        sectionTabsHost.tabBar = controller.tabBar
        sectionTabsHost.translatesAutoresizingMaskIntoConstraints = false
        view.insertSubview(sectionTabsHost, aboveSubview: splitController.view)
        NSLayoutConstraint.activate([
            sectionTabsHost.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            sectionTabsHost.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            sectionTabsHost.topAnchor.constraint(equalTo: view.topAnchor),
            sectionTabsHost.bottomAnchor.constraint(equalTo: view.bottomAnchor),
        ])
        addChild(controller)
        sectionTabsHost.addSubview(controller.view)
        controller.view.frame = sectionTabsHost.bounds
        controller.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        controller.didMove(toParent: self)
        if #available(iOS 27.1, *) {
            setNeedsUpdateOfVerticalBarConfiguration()
        }
    }

    private func setRootDestination(_ route: String) {
        displaysMainContent = route == "main"
        displaysOpenedGrades = route == "grades"
        if displaysMainContent || displaysOpenedGrades {
            updateNavigationTitle(displaysOpenedGrades ? AppSection.grades.title : selectedSection.title)
        }
        scheduleChromeUpdate()
    }

    private func setWebsiteAvailable(_ available: Bool) {
        isWebsiteAvailable = available
        if #available(iOS 18.0, *) {
            sectionTabs?.setSections(sectionTabSections)
        }
    }

    private func setFragmentDestination(_ route: String) {
        displaysWebsite = route == "website"
        if displaysWebsite {
            updateNavigationTitle("beste.schule")
            if #available(iOS 18.0, *) {
                sectionTabs?.select(.website)
            }
            scheduleChromeUpdate()
            return
        }
        guard let section = AppSection(rawValue: route) else { return }
        selectedSection = section
        updateNavigationTitle(section.title, backwards: section == .home)
        if let index = AppSection.allCases.firstIndex(of: section) {
            tabBar.selectedItem = tabBar.items?.first(where: { $0.tag == index })
        }
        if #available(iOS 18.0, *) {
            sectionTabs?.select(section)
        }
        scheduleChromeUpdate()
    }

    private func updateNavigationTitle(_ title: String, backwards: Bool = false) {
        navigationTitleView.update(
            title: title,
            // Keeps the title clear of the average and the offline icon on narrow screens
            trailingInset: (title == AppSection.grades.title ? 110 : 16) + (isOffline ? 54 : 0),
            backwards: backwards,
            animated: view.window != nil && !contentNavigationController.isNavigationBarHidden
        )
    }

    private func setCanNavigateBack(_ canNavigateBack: Bool) {
        self.canNavigateBack = canNavigateBack
        scheduleChromeUpdate()
    }

    private func applyTheme(isDark: Bool, usesSystemAppearance: Bool) {
        isDarkTheme = isDark
        self.usesSystemAppearance = usesSystemAppearance
        let style: UIUserInterfaceStyle = usesSystemAppearance ? .unspecified : (isDark ? .dark : .light)
        overrideUserInterfaceStyle = style
        view.window?.overrideUserInterfaceStyle = style
        splitController.overrideUserInterfaceStyle = style
        contentNavigationController?.overrideUserInterfaceStyle = style
        contentHostController?.overrideUserInterfaceStyle = style
        composeController?.overrideUserInterfaceStyle = style
        sidebarController?.overrideUserInterfaceStyle = style
        easterEggOverlayController?.overrideUserInterfaceStyle = style
        sectionTabsController?.overrideUserInterfaceStyle = style
    }

    private func updatePrimaryTabs(labels: String, selectedIndex: Int, visible: Bool) {
        guard #available(iOS 26.0, *), contentHostController != nil else { return }
        if visible {
            let titles = labels.split(separator: "\u{001F}", omittingEmptySubsequences: false).map(String.init)
            primaryTabsContent.update(titles: titles, selectedIndex: selectedIndex)
        }
        guard visible != primaryTabsVisible else { return }
        primaryTabsVisible = visible
        primaryTabsUsesComposeProgress = false
        if let animator = primaryTabsAnimator {
            animator.stopAnimation(false)
            animator.finishAnimation(at: .current)
        }
        if visible {
            primaryTabsContent.isHidden = false
        }
        primaryTabsContent.isUserInteractionEnabled = visible
        if primaryTabsContent.superview == nil {
            primaryTabsContent.setTabsVisible(false)
            view.addSubview(primaryTabsContent)
        }
        view.insertSubview(primaryTabsContent, belowSubview: easterEggOverlayController.view)
        layoutPrimaryTabs()
        setPrimaryTabsScrollEdgeInteractionEnabled(visible)
        let animator = UIViewPropertyAnimator(
            duration: UIAccessibility.isReduceMotionEnabled ? 0 : 0.3,
            curve: .easeInOut
        ) {
            self.primaryTabsContent.alpha = visible ? 1 : 0
            self.primaryTabsContent.setTabsVisible(visible)
        }
        animator.addCompletion { [weak self] _ in
            guard let self, self.primaryTabsVisible == visible else { return }
            self.primaryTabsContent.isHidden = !visible
            if !visible {
                self.setPrimaryTabsScrollEdgeInteractionEnabled(false)
                self.primaryTabsContent.removeFromSuperview()
            }
            self.primaryTabsAnimator = nil
            self.updateComposeInsets()
        }
        primaryTabsAnimator = animator
        animator.startAnimation()
    }

    private func updatePrimaryTabsVisibility(_ progress: CGFloat) {
        guard primaryTabsVisible, progress < 1 || primaryTabsUsesComposeProgress else { return }
        primaryTabsUsesComposeProgress = progress < 1
        primaryTabsAnimator?.stopAnimation(true)
        primaryTabsAnimator = nil
        UIView.performWithoutAnimation {
            primaryTabsContent.alpha = progress
            primaryTabsContent.setTabsVisibilityProgress(progress)
            primaryTabsContent.isHidden = progress == 0
            primaryTabsContent.isUserInteractionEnabled = progress == 1
        }
        setPrimaryTabsScrollEdgeInteractionEnabled(progress > 0.5)
    }

    private func setPrimaryTabsScrollEdgeInteractionEnabled(_ enabled: Bool) {
        guard #available(iOS 26.0, *) else { return }
        let interaction = primaryTabsContent.interactions.first {
            $0 is UIScrollEdgeElementContainerInteraction
        } as? UIScrollEdgeElementContainerInteraction
        if enabled {
            guard interaction == nil else { return }
            let interaction = UIScrollEdgeElementContainerInteraction()
            interaction.scrollView = contentHostController.scrollView
            interaction.edge = .top
            primaryTabsContent.addInteraction(interaction)
        } else if let interaction {
            UIView.animate(
                withDuration: UIAccessibility.isReduceMotionEnabled ? 0 : 0.3,
                delay: 0,
                options: [.curveEaseInOut, .beginFromCurrentState, .allowUserInteraction]
            ) {
                interaction.scrollView = nil
                self.primaryTabsContent.removeInteraction(interaction)
                self.contentHostController.scrollView.setNeedsLayout()
                self.contentHostController.scrollView.layoutIfNeeded()
            }
        }
    }

    private func layoutPrimaryTabs() {
        guard contentHostController != nil, primaryTabsContent.superview === view else { return }
        let hostView = view!
        let navigationBar = contentNavigationController.navigationBar
        let navigationBottom = navigationBar.convert(navigationBar.bounds, to: hostView).maxY
        let splitFrame = splitController.view.convert(splitController.view.bounds, to: hostView)
        var contentMinX = splitFrame.minX + contentHostController.view.safeAreaInsets.left
        let contentMaxX = splitFrame.maxX - contentHostController.view.safeAreaInsets.right

        if usesSidebar,
           let primaryView = splitController.viewController(for: .primary)?.viewIfLoaded,
           primaryView.window === hostView.window, primaryView.superview != nil {
            let primaryFrame: CGRect
            if let primaryLayer = primaryView.layer.presentation(),
               let hostLayer = hostView.layer.presentation() {
                primaryFrame = primaryLayer.convert(primaryLayer.bounds, to: hostLayer)
            } else {
                primaryFrame = primaryView.convert(primaryView.bounds, to: hostView)
            }
            let visiblePrimaryFrame = primaryFrame.intersection(splitFrame)
            if !visiblePrimaryFrame.isNull, visiblePrimaryFrame.width > 1 {
                contentMinX = max(contentMinX, visiblePrimaryFrame.maxX)
            }
        }

        let frame = CGRect(
            x: contentMinX,
            y: navigationBottom,
            width: max(0, contentMaxX - contentMinX),
            height: 56
        )
        guard primaryTabsContent.frame != frame else { return }
        UIView.performWithoutAnimation {
            primaryTabsContent.frame = frame
            primaryTabsContent.layoutIfNeeded()
        }
    }

    private func registerComposeTitleFont() -> UIFont {
        registerBundledFont(named: "KeaniaOne-Regular", resource: "KeaniaOne-Regular")
        return UIFont(name: "KeaniaOne-Regular", size: 24) ?? UIFont.systemFont(ofSize: 24)
    }

    private func nativeBodyFont(ofSize size: CGFloat) -> UIFont {
        UIFont(name: "Sniglet-Regular", size: size) ?? UIFont.systemFont(ofSize: size)
    }

    private func registerBundledFont(named fontName: String, resource: String) {
        guard UIFont(name: fontName, size: 12) == nil,
              let fontURL = Bundle.main.url(
                  forResource: resource,
                  withExtension: "ttf",
                  subdirectory: "compose-resources/composeResources/bestenotenapp.composeapp.generated.resources/font"
              ) else { return }
        CTFontManagerRegisterFontsForURL(fontURL as CFURL, .process, nil)
    }

    private func scheduleChromeUpdate() {
        guard !isChromeUpdateScheduled else { return }
        isChromeUpdateScheduled = true
        DispatchQueue.main.async { [weak self] in
            self?.isChromeUpdateScheduled = false
            self?.updateChrome(animated: true)
        }
    }

    private func updateChrome(animated: Bool) {
        guard isViewLoaded else { return }
        let visible = displaysMainContent || displaysOpenedGrades
        let sidebarVisible = displaysMainContent && usesSidebar
        let compactChromeVisible = visible && !sidebarVisible
        let shouldShowSectionTabs = usesSectionTabs && displaysMainContent && compactChromeVisible
        let shouldShowBottomTabs =
            !usesSectionTabs && displaysMainContent && compactChromeVisible && !displaysWebsite &&
            (selectedSection == .home || selectedSection == .settings)

        if contentNavigationController.isNavigationBarHidden == visible {
            contentNavigationController.setNavigationBarHidden(!visible, animated: animated)
        }

        let displayMode: UISplitViewController.DisplayMode = sidebarVisible && !isSidebarCollapsed ? .oneBesideSecondary : .secondaryOnly
        if splitController.preferredDisplayMode != displayMode {
            splitController.preferredDisplayMode = displayMode
            splitController.view.setNeedsLayout()
        }
        let primaryController = sidebarVisible ? sidebarController : nil
        if splitController.viewController(for: .primary) !== primaryController {
            splitController.setViewController(primaryController, for: .primary)
            splitController.view.setNeedsLayout()
        }
        let leftBarButtonItem = sidebarVisible
            ? sidebarToggleItem
            : (compactChromeVisible && canNavigateBack ? composeBackItem : nil)
        let item = contentHostController.navigationItem
        let animateItems = animated && view.window != nil && !UIAccessibility.isReduceMotionEnabled
        // UIKit interrupts the first transition if both sides change together
        var staggerItems = animateItems
        if #available(iOS 27.1, *), traitCollection.verticalBarEdge != .unspecified {
            staggerItems = false
        }
        let deferLeft = staggerItems && leftBarButtonItem == nil && item.rightBarButtonItems?.isEmpty == false
        if !staggerItems || leftBarButtonItem != nil && pendingLeftRemoval {
            pendingBarUpdate?.cancel()
            pendingBarUpdate = nil
        }
        if pendingBarUpdate == nil && item.leftBarButtonItem !== leftBarButtonItem {
            if !deferLeft {
                item.setLeftBarButton(leftBarButtonItem, animated: animateItems)
            }
            if staggerItems && (deferLeft || leftBarButtonItem != nil) {
                pendingLeftRemoval = deferLeft
                let update = DispatchWorkItem { [weak self] in
                    guard let self else { return }
                    self.pendingBarUpdate = nil
                    if deferLeft {
                        self.contentHostController.navigationItem.setLeftBarButton(nil, animated: true)
                    }
                    self.scheduleChromeUpdate()
                }
                pendingBarUpdate = update
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.14, execute: update)
            }
        }
        if pendingBarUpdate == nil || pendingLeftRemoval {
            updateRightBarButtonItems(animated: animateItems)
        }
        composeBackGesture.isEnabled = compactChromeVisible && canNavigateBack
        sidebarRevealGesture.isEnabled = sidebarVisible && !canNavigateBack
        if #available(iOS 18.0, *), let sectionTabs, sectionTabs.isTabBarHidden == shouldShowSectionTabs {
            sectionTabs.setTabBarHidden(
                !shouldShowSectionTabs,
                animated: animated && view.window != nil && !UIAccessibility.isReduceMotionEnabled
            )
        }
        updateBottomTabs(visible: shouldShowBottomTabs, animated: animated)
        refreshSidebarPresentationIfNeeded()
    }

    private func updateComposeInsets() {
        guard composeController != nil else { return }
        let baseTop = contentHostController.view.safeAreaInsets.top
        let chromeBottom: CGFloat
        if (displaysMainContent || displaysOpenedGrades) && !contentNavigationController.isNavigationBarHidden {
            let navigationBarBottom = contentNavigationController.navigationBar.convert(
                contentNavigationController.navigationBar.bounds,
                to: contentHostController.view
            ).maxY
            chromeBottom = navigationBarBottom
        } else {
            chromeBottom = baseTop
        }
        bridge.contentTopInsetChanged(points: Double(max(baseTop, chromeBottom)))
        var bottomBarHeight = bottomTabsVisible ? tabBar.bounds.height : 0
        if #available(iOS 18.0, *), !bottomTabsVisible, let sectionTabs {
            bottomBarHeight = sectionTabs.bottomBarHeight
        }
        if #available(iOS 27.1, *) {
            let barMargin: CGFloat = traitCollection.verticalBarEdge == .unspecified ? 0 : 12
            let isRightBar = (traitCollection.verticalBarEdge == .trailing) == (traitCollection.layoutDirection == .leftToRight)
            contentHostController.additionalSafeAreaInsets.left = isRightBar ? 0 : -min(barMargin, view.safeAreaInsets.left)
            contentHostController.additionalSafeAreaInsets.right = isRightBar ? -min(barMargin, view.safeAreaInsets.right) : 0
            navigationTitleView.centerOffset =
                (contentHostController.additionalSafeAreaInsets.left - contentHostController.additionalSafeAreaInsets.right) / 2
        }
        bridge.verticalBarInsetReductionChanged(
            left: Double(-contentHostController.additionalSafeAreaInsets.left),
            right: Double(-contentHostController.additionalSafeAreaInsets.right)
        )
        tabBar.layoutIfNeeded()
        let barSpacing = tabBar.subviews.map { tabBar.bounds.maxY - $0.frame.maxY }.min() ?? view.safeAreaInsets.bottom
        let barsBottom = bottomBarHeight + barSpacing
        contentHostController.additionalSafeAreaInsets.bottom = bottomBarHeight > 0 ? barsBottom - view.safeAreaInsets.bottom : 0
        let toastLift = max(0, bottomBarHeight - view.safeAreaInsets.bottom)
        bridge.contentBottomBarInsetChanged(points: Double(barsBottom), toastLift: Double(toastLift))
        storeUpdateBannerBottomConstraint?.constant = view.safeAreaInsets.bottom - barsBottom
    }

    private func updateBottomTabs(visible: Bool, animated: Bool) {
        guard visible != bottomTabsVisible else {
            updateComposeInsets()
            return
        }
        bottomTabsVisible = visible
        bottomTabsAnimationGeneration += 1
        let animationGeneration = bottomTabsAnimationGeneration
        tabBar.isUserInteractionEnabled = visible

        view.layoutIfNeeded()
        let hiddenTransform = CGAffineTransform(
            translationX: 0,
            y: tabBar.bounds.height + view.safeAreaInsets.bottom + 12
        )

        guard animated, view.window != nil, !UIAccessibility.isReduceMotionEnabled else {
            tabBar.layer.removeAllAnimations()
            tabBar.isHidden = !visible
            tabBar.transform = visible ? .identity : hiddenTransform
            updateComposeInsets()
            return
        }

        if tabBar.isHidden {
            tabBar.transform = hiddenTransform
            contentHostController.additionalSafeAreaInsets.bottom = 0
            tabBar.isHidden = false
        }
        UIView.animate(
            withDuration: 0.42,
            delay: 0,
            usingSpringWithDamping: 0.9,
            initialSpringVelocity: 0.1,
            options: [.beginFromCurrentState, .allowUserInteraction]
        ) {
            self.tabBar.transform = visible ? .identity : hiddenTransform
            self.updateComposeInsets()
            self.view.layoutIfNeeded()
        } completion: { [weak self] _ in
            guard let self, self.bottomTabsAnimationGeneration == animationGeneration else { return }
            self.tabBar.isHidden = !visible
        }
    }

    private func select(_ section: AppSection) {
        if section != selectedSection {
            bridge.performClickHaptic()
        }
        selectedSection = section
        bridge.selectFragment(route: section.rawValue)
        setFragmentDestination(section.rawValue)
    }

    func tabBar(_ tabBar: UITabBar, didSelect item: UITabBarItem) {
        guard AppSection.allCases.indices.contains(item.tag) else { return }
        select(AppSection.allCases[item.tag])
    }

    @objc private func composeBackTapped() {
        bridge.performClickHaptic()
        navigateComposeBack()
    }

    private func navigateComposeBack() {
        _ = bridge.navigateBack()
    }

    @objc private func toggleAppSidebar() {
        bridge.performClickHaptic()
        if splitController.displayMode == .secondaryOnly {
            isSidebarCollapsed = false
            splitController.preferredDisplayMode = .oneBesideSecondary
            splitController.show(.primary)
        } else {
            isSidebarCollapsed = true
            splitController.preferredDisplayMode = .secondaryOnly
            splitController.hide(.primary)
        }
    }

    @objc private func handleComposeBackGesture(_ gesture: UIScreenEdgePanGestureRecognizer) {
        guard gesture.state == .ended, gesture.translation(in: gesture.view).x > 44 else { return }
        navigateComposeBack()
    }

    @objc private func handleSidebarRevealGesture(_ gesture: UIScreenEdgePanGestureRecognizer) {
        guard gesture.state == .ended, gesture.translation(in: gesture.view).x > 44 else { return }
        isSidebarCollapsed = false
        splitController.preferredDisplayMode = .oneBesideSecondary
        splitController.show(.primary)
    }

    @objc private func handleTrackpadBackGesture(_ gesture: UIPanGestureRecognizer) {
        let width = max(contentNavigationController.view.bounds.width, 1)
        let translation = gesture.translation(in: view).x
        switch gesture.state {
        case .began, .changed:
            bridge.trackpadBackChanged(fraction: Double(translation / width))
        case .ended, .cancelled, .failed:
            let velocity = gesture.velocity(in: view).x
            let projected = translation + velocity * 0.2
            let complete = gesture.state == .ended && velocity > -20 && projected > width / 2
            bridge.trackpadBackEnded(complete: complete)
        default:
            break
        }
    }

    func gestureRecognizer(
        _ gestureRecognizer: UIGestureRecognizer,
        shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer
    ) -> Bool {
        gestureRecognizer === trackpadBackGesture
    }

    func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer === trackpadBackGesture {
            let translation = trackpadBackGesture.translation(in: view)
            guard translation.x > 0, translation.x > abs(translation.y) * 1.5,
                  let hitView = view.hitTest(trackpadBackGesture.location(in: view), with: nil),
                  hitView.isDescendant(of: contentNavigationController.view) || hitView.isDescendant(of: primaryTabsContent),
                  !hitView.isDescendant(of: sidebarController.view) else { return false }
            var currentView: UIView? = hitView
            while let current = currentView {
                if current is UISlider { return false }
                currentView = current.superview
            }
            return bridge.trackpadBackShouldBegin()
        }
        guard gestureRecognizer === sidebarRevealGesture else { return true }
        return displaysMainContent && usesSidebar && !canNavigateBack &&
            splitController.displayMode == .secondaryOnly
    }

    func splitViewController(
        _ splitViewController: UISplitViewController,
        topColumnForCollapsingToProposedTopColumn proposedTopColumn: UISplitViewController.Column
    ) -> UISplitViewController.Column {
        .secondary
    }

    func splitViewController(
        _ splitViewController: UISplitViewController,
        displayModeForExpandingToProposedDisplayMode proposedDisplayMode: UISplitViewController.DisplayMode
    ) -> UISplitViewController.DisplayMode {
        usesSidebar && displaysMainContent ? .oneBesideSecondary : .secondaryOnly
    }
}

extension UIColor {
    /// systemYellow, darkened in light mode for better contrast on light backgrounds.
    static let appYellow = UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? .systemYellow.resolvedColor(with: traits)
            : UIColor(red: 0.85, green: 0.66, blue: 0.0, alpha: 1)
    }
}

extension NativeChromeViewController: UIPopoverPresentationControllerDelegate {
    func adaptivePresentationStyle(for controller: UIPresentationController) -> UIModalPresentationStyle {
        .none
    }
}

import UIKit

final class SectionTabBarHostView: UIView {
    weak var tabBar: UITabBar?

    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        guard let tabBar, !tabBar.isHidden, let view = super.hitTest(point, with: event) else { return nil }
        // Only the tabs themselves, not the bar or the empty tab content spanning the whole view
        let frame = view.convert(view.bounds, to: self)
        return frame.width < bounds.width - 1 && frame.height < bounds.height - 1 ? view : nil
    }
}

@available(iOS 18.0, *)
final class SectionTabBarController: UITabBarController, UITabBarControllerDelegate {
    private final class ContentViewController: UIViewController {
        override func viewSafeAreaInsetsDidChange() {
            super.viewSafeAreaInsetsDidChange()
            (tabBarController as? SectionTabBarController)?.contentInsetsChanged()
        }
    }

    private let sectionSelected: (AppSection) -> Void
    private let contentInsetsChanged: () -> Void

    var bottomBarHeight: CGFloat {
        let inset = selectedViewController?.viewIfLoaded?.safeAreaInsets.bottom ?? 0
        return inset > view.safeAreaInsets.bottom ? inset : 0
    }

    init(
        sections: [AppSection],
        font: UIFont,
        sectionSelected: @escaping (AppSection) -> Void,
        contentInsetsChanged: @escaping () -> Void
    ) {
        self.sectionSelected = sectionSelected
        self.contentInsetsChanged = contentInsetsChanged
        super.init(nibName: nil, bundle: nil)
        delegate = self
        setSections(sections)
        let titleAttributes: [NSAttributedString.Key: Any] = [.font: font]
        let appearance = UITabBarAppearance()
        for layout in [appearance.stackedLayoutAppearance, appearance.inlineLayoutAppearance, appearance.compactInlineLayoutAppearance] {
            layout.normal.titleTextAttributes = titleAttributes
            layout.selected.titleTextAttributes = titleAttributes
        }
        tabBar.standardAppearance = appearance
        tabBar.scrollEdgeAppearance = appearance
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
    }

    func setSections(_ sections: [AppSection]) {
        guard tabs.map(\.identifier) != sections.map(\.rawValue) else { return }
        let selectedIdentifier = selectedTab?.identifier
        let existingTabs = Dictionary(uniqueKeysWithValues: tabs.map { ($0.identifier, $0) })
        let newTabs = sections.map { section in
            existingTabs[section.rawValue] ?? UITab(
                title: section.title,
                image: UIImage(named: section.imageName)?.withRenderingMode(.alwaysTemplate),
                identifier: section.rawValue
            ) { _ in ContentViewController() }
        }
        setTabs(newTabs, animated: viewIfLoaded?.window != nil && !UIAccessibility.isReduceMotionEnabled)
        if let tab = tabs.first(where: { $0.identifier == selectedIdentifier }) {
            selectedTab = tab
        }
    }

    func select(_ section: AppSection) {
        guard let tab = tabs.first(where: { $0.identifier == section.rawValue }) else { return }
        selectedTab = tab
    }

    func tabBarController(_ tabBarController: UITabBarController, shouldSelectTab tab: UITab) -> Bool {
        if let section = AppSection(rawValue: tab.identifier) {
            DispatchQueue.main.async { [sectionSelected] in sectionSelected(section) }
        }
        return true
    }
}

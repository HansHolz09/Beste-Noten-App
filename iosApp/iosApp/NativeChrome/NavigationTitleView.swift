import UIKit

final class NavigationTitleView: UIView {
    private let font: UIFont
    weak var navigationController: UINavigationController?
    var centerOffset: CGFloat = 0 {
        didSet { centerConstraint?.constant = centerOffset }
    }
    // UIKit moves the title view when bar buttons change, so the labels are centered in the visible content area
    private let labels = UIView()
    private let leadingGuide = UILayoutGuide()
    private var centerConstraint: NSLayoutConstraint?
    private var trailingConstraint: NSLayoutConstraint?
    private var titleLabel: UILabel?

    init(font: UIFont) {
        self.font = font
        super.init(frame: CGRect(x: 0, y: 0, width: 220, height: ceil(font.lineHeight)))
        labels.translatesAutoresizingMaskIntoConstraints = false
        labels.isUserInteractionEnabled = false
        labels.addLayoutGuide(leadingGuide)
        isUserInteractionEnabled = false
        isAccessibilityElement = true
        accessibilityTraits = .header
        setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override var intrinsicContentSize: CGSize {
        CGSize(width: 220, height: ceil(font.lineHeight))
    }

    override func didMoveToWindow() {
        super.didMoveToWindow()
        labels.removeFromSuperview()
        guard window != nil, let navigationController else { return }
        navigationController.navigationBar.addSubview(labels)
        let guide = navigationController.view.safeAreaLayoutGuide
        let centerConstraint = labels.centerXAnchor.constraint(equalTo: guide.centerXAnchor, constant: centerOffset)
        self.centerConstraint = centerConstraint
        var barGuide = guide
        if #available(iOS 26.0, *) {
            // Excludes the window controls on iPad
            barGuide = navigationController.view.layoutGuide(for: .safeArea(cornerAdaptation: .horizontal))
        }
        NSLayoutConstraint.activate([
            leadingGuide.leadingAnchor.constraint(equalTo: barGuide.leadingAnchor),
            centerConstraint,
            labels.centerYAnchor.constraint(equalTo: centerYAnchor),
            labels.widthAnchor.constraint(equalTo: guide.widthAnchor),
            labels.heightAnchor.constraint(equalToConstant: ceil(font.lineHeight)),
        ])
    }

    func update(title: String, trailingInset: CGFloat, backwards: Bool, animated: Bool) {
        guard titleLabel?.text != title else {
            trailingConstraint?.constant = -trailingInset
            return
        }
        let outgoingLabel = titleLabel
        let incomingLabel = UILabel()
        incomingLabel.translatesAutoresizingMaskIntoConstraints = false
        incomingLabel.font = font
        incomingLabel.textColor = .label
        incomingLabel.lineBreakMode = .byTruncatingTail
        incomingLabel.adjustsFontSizeToFitWidth = title != AppSection.home.title
        incomingLabel.minimumScaleFactor = 0.75
        incomingLabel.text = title
        incomingLabel.isAccessibilityElement = false
        labels.addSubview(incomingLabel)
        let centerConstraint = incomingLabel.centerXAnchor.constraint(equalTo: labels.centerXAnchor)
        centerConstraint.priority = .defaultLow
        let trailingConstraint = incomingLabel.trailingAnchor.constraint(lessThanOrEqualTo: labels.trailingAnchor, constant: -trailingInset)
        self.trailingConstraint = trailingConstraint
        NSLayoutConstraint.activate([
            centerConstraint,
            trailingConstraint,
            incomingLabel.centerYAnchor.constraint(equalTo: labels.centerYAnchor),
            incomingLabel.leadingAnchor.constraint(greaterThanOrEqualTo: leadingGuide.leadingAnchor, constant: title == AppSection.home.title ? 16 : 64),
        ])
        UIView.performWithoutAnimation { labels.layoutIfNeeded() }
        titleLabel = incomingLabel
        accessibilityLabel = title

        guard animated, outgoingLabel != nil, !UIAccessibility.isReduceMotionEnabled else {
            for subview in labels.subviews where subview !== incomingLabel {
                subview.layer.removeAllAnimations()
                subview.removeFromSuperview()
            }
            return
        }

        let distance: CGFloat = backwards ? -16 : 16
        incomingLabel.alpha = 0
        incomingLabel.transform = CGAffineTransform(translationX: distance, y: 0)
        UIView.animate(
            withDuration: 0.28,
            delay: 0,
            options: [.curveEaseInOut, .beginFromCurrentState, .allowUserInteraction]
        ) {
            incomingLabel.alpha = 1
            incomingLabel.transform = .identity
            outgoingLabel?.alpha = 0
            outgoingLabel?.transform = CGAffineTransform(translationX: -distance, y: 0)
        } completion: { _ in
            outgoingLabel?.removeFromSuperview()
        }
    }
}

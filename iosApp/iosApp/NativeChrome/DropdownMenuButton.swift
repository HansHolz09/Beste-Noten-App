import UIKit

final class DropdownMenuButton: UIButton {
    override func contextMenuInteraction(
        _ interaction: UIContextMenuInteraction,
        willEndFor configuration: UIContextMenuConfiguration,
        animator: (any UIContextMenuInteractionAnimating)?
    ) {
        super.contextMenuInteraction(interaction, willEndFor: configuration, animator: animator)
        sendActions(for: .editingDidEnd)
        guard let animator else {
            sendActions(for: .editingDidEndOnExit)
            return
        }
        animator.addCompletion { [weak self] in
            self?.sendActions(for: .editingDidEndOnExit)
        }
    }
}

package ch.rmy.android.http_shortcuts.activities.shortcutwidget

import androidx.compose.runtime.Stable
import ch.rmy.android.http_shortcuts.activities.variablewidget.models.SelectableShortcut
import ch.rmy.android.http_shortcuts.data.domains.shortcuts.ShortcutId
import ch.rmy.android.http_shortcuts.data.enums.FontWeight
import ch.rmy.android.http_shortcuts.data.enums.PaddingType
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType

@Stable
data class ShortcutWidgetSettingsViewState(
    val showIcon: Boolean,
    val iconScale: Float,
    val selectableShortcuts: List<SelectableShortcut>,
    val selectedShortcutId: ShortcutId?,
    val background: WidgetBackgroundType?,
    val titleText: String,
    val titleSize: Float,
    val titleColor: Int,
    val titleFontWeight: FontWeight,
    val subtitleText: String,
    val subtitleSize: Float,
    val subtitleColor: Int,
    val subtitleFontWeight: FontWeight,
    val padding: PaddingType,
) {
    val isSaveEnabled
        get() = selectedShortcutId != null

    val titleColorFormatted
        get() = String.format("#%08x", titleColor)
    val subtitleColorFormatted
        get() = String.format("#%08x", subtitleColor)
}

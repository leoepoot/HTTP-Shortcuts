package ch.rmy.android.http_shortcuts.activities.shortcutwidget

import android.app.Application
import android.graphics.Color
import android.net.Uri
import ch.rmy.android.framework.viewmodel.BaseViewModel
import ch.rmy.android.http_shortcuts.activities.variablewidget.models.SelectableShortcut
import ch.rmy.android.http_shortcuts.data.domains.shortcuts.ShortcutId
import ch.rmy.android.http_shortcuts.data.domains.shortcuts.ShortcutRepository
import ch.rmy.android.http_shortcuts.data.domains.widgets.ShortcutWidgetsRepository
import ch.rmy.android.http_shortcuts.data.enums.FontWeight
import ch.rmy.android.http_shortcuts.data.enums.PaddingType
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType
import ch.rmy.android.http_shortcuts.data.enums.WidgetTextSource
import ch.rmy.android.http_shortcuts.data.models.Shortcut
import ch.rmy.android.http_shortcuts.navigation.NavigationDestination
import ch.rmy.android.http_shortcuts.widget.WidgetConstants
import ch.rmy.android.http_shortcuts.widget.WidgetImageUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ShortcutWidgetSettingsViewModel
@Inject
constructor(
    application: Application,
    private val shortcutWidgetsRepository: ShortcutWidgetsRepository,
    private val shortcutRepository: ShortcutRepository,
) : BaseViewModel<ShortcutWidgetSettingsViewModel.InitData, ShortcutWidgetSettingsViewState>(application) {

    private lateinit var shortcuts: List<Shortcut>

    override suspend fun initialize(data: InitData): ShortcutWidgetSettingsViewState {
        val widget = data.widgetId
            ?.let {
                shortcutWidgetsRepository.getShortcutWidgetById(it)
            }

        shortcuts = shortcutRepository.getShortcuts()
        val selectableShortcuts = shortcuts.map { it.toSelectableShortcut() }
        val selectedShortcutId = widget
            ?.let { widgetShortcut ->
                shortcuts.find { it.id == widgetShortcut.shortcutId }?.id
            }
            ?: shortcuts.firstOrNull()?.id

        return ShortcutWidgetSettingsViewState(
            showIcon = widget?.showIcon != false,
            iconScale = widget?.iconScale ?: 1f,
            selectableShortcuts = selectableShortcuts,
            selectedShortcutId = selectedShortcutId,
            background = widget?.background ?: WidgetBackgroundType.Color(WidgetConstants.DEFAULT_BACKGROUND_COLOR),
            titleText = widget?.titleText ?: "",
            titleSize = widget?.titleSize ?: WidgetConstants.DEFAULT_TITLE_SIZE,
            titleColor = widget?.titleColor?.let { runCatching { Color.parseColor(it) }.getOrNull() } ?: WidgetConstants.DEFAULT_TITLE_COLOR,
            titleFontWeight = widget?.titleFontWeight?.let { FontWeight.fromWeight(it) } ?: WidgetConstants.DEFAULT_TITLE_FONT_WEIGHT,
            subtitleText = widget?.subtitleText ?: "",
            subtitleSize = widget?.subtitleSize ?: WidgetConstants.DEFAULT_SUBTITLE_SIZE,
            subtitleColor = widget?.subtitleColor?.let { runCatching { Color.parseColor(it) }.getOrNull() } ?: WidgetConstants.DEFAULT_SUBTITLE_COLOR,
            subtitleFontWeight = widget?.subtitleFontWeight?.let { FontWeight.fromWeight(it) } ?: WidgetConstants.DEFAULT_SUBTITLE_FONT_WEIGHT,
            padding = widget?.padding ?: PaddingType.DEFAULT,
        )
    }

    private fun Shortcut.toSelectableShortcut() =
        SelectableShortcut(
            shortcutId = id,
            name = name,
            description = description,
        )

    fun onShortcutSelected(shortcutId: ShortcutId?) = runAction {
        val shortcut = shortcuts.find { it.id == shortcutId }
        updateViewState {
            copy(
                selectedShortcutId = shortcutId,
                titleText = if (titleText.isBlank()) shortcut?.name ?: "" else titleText,
                subtitleText = if (subtitleText.isBlank()) shortcut?.description ?: "" else subtitleText,
            )
        }
    }

    fun onShowIconChanged(enabled: Boolean) = runAction {
        updateViewState {
            copy(showIcon = enabled)
        }
    }

    fun onIconScaleChanged(scale: Float) = runAction {
        updateViewState {
            copy(iconScale = scale)
        }
    }

    fun onBackgroundSelected(background: WidgetBackgroundType?) = runAction {
        cleanupOldImageIfNeeded(viewState.background, background)
        updateViewState {
            copy(background = background)
        }
    }

    fun onBackgroundImagePicked(uri: Uri) = runAction {
        val fileName = WidgetImageUtil.saveImageFromUri(
            context = getApplication(),
            imageUri = uri,
        ) ?: skipAction()
        val newBackground = WidgetBackgroundType.Image(fileName)
        cleanupOldImageIfNeeded(viewState.background, newBackground)
        updateViewState {
            copy(background = newBackground)
        }
    }

    private suspend fun cleanupOldImageIfNeeded(oldBackground: WidgetBackgroundType?, newBackground: WidgetBackgroundType?) {
        val oldFile = (oldBackground as? WidgetBackgroundType.Image)?.fileName ?: return
        val newFile = (newBackground as? WidgetBackgroundType.Image)?.fileName
        if (oldFile != newFile) {
            WidgetImageUtil.deleteImage(getApplication(), oldFile)
        }
    }

    fun onTitleSizeChanged(size: Float) = runAction {
        updateViewState {
            copy(titleSize = size)
        }
    }

    fun onTitleFontWeightChanged(weight: FontWeight) = runAction {
        updateViewState {
            copy(titleFontWeight = weight)
        }
    }

    fun onTitleColorChanged(color: Int) = runAction {
        updateViewState {
            copy(titleColor = color)
        }
    }

    fun onTitleTextChanged(text: String) = runAction {
        updateViewState {
            copy(titleText = text)
        }
    }

    fun onSubtitleTextChanged(text: String) = runAction {
        updateViewState {
            copy(subtitleText = text)
        }
    }

    fun onSubtitleSizeChanged(size: Float) = runAction {
        updateViewState {
            copy(subtitleSize = size)
        }
    }

    fun onSubtitleFontWeightChanged(weight: FontWeight) = runAction {
        updateViewState {
            copy(subtitleFontWeight = weight)
        }
    }

    fun onSubtitleColorChanged(color: Int) = runAction {
        updateViewState {
            copy(subtitleColor = color)
        }
    }

    fun onPaddingChanged(padding: PaddingType) = runAction {
        updateViewState {
            copy(padding = padding)
        }
    }

    fun onCreateButtonClicked() = runAction {
        val shortcutId = viewState.selectedShortcutId ?: skipAction()
        closeScreen(
            result = NavigationDestination.ShortcutWidget.Result(
                shortcutId = shortcutId,
                labelColor = viewState.titleColorFormatted,
                showLabel = true,
                showIcon = viewState.showIcon,
                iconScale = viewState.iconScale,
                background = viewState.background,
                titleSize = viewState.titleSize,
                titleColor = viewState.titleColorFormatted,
                titleFontWeight = viewState.titleFontWeight.weight,
                titleSource = WidgetTextSource.CUSTOM,
                titleText = viewState.titleText,
                subtitleSource = WidgetTextSource.CUSTOM,
                subtitleText = viewState.subtitleText,
                subtitleSize = viewState.subtitleSize,
                subtitleColor = viewState.subtitleColorFormatted,
                subtitleFontWeight = viewState.subtitleFontWeight.weight,
                padding = viewState.padding,
            ),
        )
    }

    fun onBackPressed() = runAction {
        closeScreen(result = NavigationDestination.ShortcutWidget.RESULT_SHORTCUT_WIDGET_SETTINGS_CANCELLED)
    }

    data class InitData(
        val widgetId: Int?,
    )
}

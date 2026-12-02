package ch.rmy.android.http_shortcuts.activities.shortcutwidget

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.rmy.android.framework.utils.FilePickerUtil
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.components.Checkbox
import ch.rmy.android.http_shortcuts.components.FontSize
import ch.rmy.android.http_shortcuts.components.FontStyleDialog
import ch.rmy.android.http_shortcuts.components.FontStyleSummary
import ch.rmy.android.http_shortcuts.components.OrderedOptionsSlider
import ch.rmy.android.http_shortcuts.components.SelectionField
import ch.rmy.android.http_shortcuts.components.SettingsButton
import ch.rmy.android.http_shortcuts.components.SettingsGroup
import ch.rmy.android.http_shortcuts.components.Spacing
import ch.rmy.android.http_shortcuts.components.TopSelectionField
import ch.rmy.android.http_shortcuts.components.VerticalSpacer
import ch.rmy.android.http_shortcuts.components.WidgetBackgroundSelector
import ch.rmy.android.http_shortcuts.data.domains.shortcuts.ShortcutId
import ch.rmy.android.http_shortcuts.data.enums.FontWeight
import ch.rmy.android.http_shortcuts.data.enums.PaddingType
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType
import ch.rmy.android.http_shortcuts.icons.EditImageContract
import ch.rmy.android.http_shortcuts.widget.WidgetConstants

private val ICON_SCALE_OPTIONS = arrayOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)

@Composable
fun ShortcutWidgetSettingsContent(
    viewState: ShortcutWidgetSettingsViewState,
    onShortcutSelected: (ShortcutId?) -> Unit,
    onShowIconChanged: (Boolean) -> Unit,
    onIconScaleChanged: (Float) -> Unit,
    onBackgroundSelected: (WidgetBackgroundType?) -> Unit,
    onBackgroundImagePicked: (Uri) -> Unit,
    onTitleSizeChanged: (Float) -> Unit,
    onTitleColorChanged: (Int) -> Unit,
    onTitleFontWeightChanged: (FontWeight) -> Unit,
    onTitleTextChanged: (String) -> Unit,
    onSubtitleTextChanged: (String) -> Unit,
    onSubtitleSizeChanged: (Float) -> Unit,
    onSubtitleColorChanged: (Int) -> Unit,
    onSubtitleFontWeightChanged: (FontWeight) -> Unit,
    onPaddingChanged: (PaddingType) -> Unit,
) {
    var styleDialogTarget by remember { mutableStateOf<ShortcutFontStyleTarget?>(null) }
    val cropImage = rememberLauncherForActivityResult(
        EditImageContract(
            title = stringResource(R.string.title_edit_widget_background),
            maxSize = WidgetConstants.WIDGET_BACKGROUND_MAX_SIZE_PX,
        ),
    ) { result ->
        if (result is EditImageContract.Result.Success) {
            onBackgroundImagePicked(result.imageUri)
        }
    }
    val pickImage = rememberLauncherForActivityResult(FilePickerUtil.PickFile) { uri ->
        uri?.let { cropImage.launch(EditImageContract.Input(it)) }
    }

    if (viewState.selectableShortcuts.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.empty_state_shortcut_widget),
                textAlign = TextAlign.Center,
                fontSize = FontSize.MEDIUM,
                lineHeight = FontSize.BIG,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.MEDIUM),
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        TopSelectionField(
            title = stringResource(R.string.label_shortcut_widget_select_shortcut),
            selectedKey = viewState.selectedShortcutId,
            items = buildList {
                add(null to stringResource(R.string.label_widget_please_select))
                viewState.selectableShortcuts.forEach { shortcut ->
                    add(shortcut.shortcutId to shortcut.name)
                }
            },
            onItemSelected = onShortcutSelected,
        )

        VerticalSpacer(18.dp)

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_appearance),
            titleBottomPadding = 18.dp,
        ) {
            WidgetBackgroundSelector(
                background = viewState.background,
                onNoneSelected = { onBackgroundSelected(null) },
                onColorSelected = { colorInt -> onBackgroundSelected(WidgetBackgroundType.Color(colorInt)) },
                onPickImage = { pickImage.launch("image/*") },
            )

            VerticalSpacer(18.dp)

            SelectionField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                title = stringResource(R.string.label_widget_padding),
                selectedKey = viewState.padding,
                items = PaddingType.entries.map { type ->
                    type to stringResource(type.labelRes)
                },
                onItemSelected = onPaddingChanged,
            )
        }

        VerticalSpacer(24.dp)
        HorizontalDivider()

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_icon),
            titleBottomPadding = 18.dp,
        ) {
            Checkbox(
                checked = viewState.showIcon,
                label = stringResource(R.string.label_show_widget_icon),
                onCheckedChange = onShowIconChanged,
            )

            if (viewState.showIcon) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.SMALL),
                    modifier = Modifier.padding(Spacing.MEDIUM),
                ) {
                    val iconSizeDp = (WidgetConstants.WIDGET_ICON_BASE_SIZE_DP * viewState.iconScale).toInt()
                    Text(text = "${stringResource(R.string.label_widget_icon_size)} · ${iconSizeDp}DP")
                    OrderedOptionsSlider(
                        modifier = Modifier.fillMaxWidth(),
                        options = ICON_SCALE_OPTIONS,
                        value = viewState.iconScale,
                        onValueChange = onIconScaleChanged,
                    )
                }
            }
        }

        VerticalSpacer(24.dp)
        HorizontalDivider()

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_main_content),
            titleBottomPadding = 18.dp,
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                label = { Text(stringResource(R.string.label_variable_widget_title)) },
                value = viewState.titleText,
                onValueChange = onTitleTextChanged,
                maxLines = 2,
            )

            SettingsButton(
                title = stringResource(R.string.label_widget_title_style),
                subtitleContent = { FontStyleSummary(viewState.titleColor, viewState.titleSize, viewState.titleFontWeight) },
                icon = painterResource(R.drawable.outline_palette_24),
                onClick = { styleDialogTarget = ShortcutFontStyleTarget.TITLE },
            )
        }

        VerticalSpacer(24.dp)
        HorizontalDivider()

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_secondary_content),
            titleBottomPadding = 18.dp,
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                label = { Text(stringResource(R.string.label_variable_widget_description)) },
                value = viewState.subtitleText,
                onValueChange = onSubtitleTextChanged,
                singleLine = true,
            )

            SettingsButton(
                title = stringResource(R.string.label_widget_subtitle_style),
                subtitleContent = { FontStyleSummary(viewState.subtitleColor, viewState.subtitleSize, viewState.subtitleFontWeight) },
                icon = painterResource(R.drawable.outline_palette_24),
                onClick = { styleDialogTarget = ShortcutFontStyleTarget.SUBTITLE },
            )
        }

        styleDialogTarget?.let { target ->
            when (target) {
                ShortcutFontStyleTarget.TITLE -> FontStyleDialog(
                    title = stringResource(R.string.label_widget_title_style),
                    color = viewState.titleColor,
                    size = viewState.titleSize,
                    weight = viewState.titleFontWeight,
                    onColorChanged = onTitleColorChanged,
                    onSizeChanged = onTitleSizeChanged,
                    onWeightChanged = onTitleFontWeightChanged,
                    onDismiss = { styleDialogTarget = null },
                )
                ShortcutFontStyleTarget.SUBTITLE -> FontStyleDialog(
                    title = stringResource(R.string.label_widget_subtitle_style),
                    color = viewState.subtitleColor,
                    size = viewState.subtitleSize,
                    weight = viewState.subtitleFontWeight,
                    onColorChanged = onSubtitleColorChanged,
                    onSizeChanged = onSubtitleSizeChanged,
                    onWeightChanged = onSubtitleFontWeightChanged,
                    onDismiss = { styleDialogTarget = null },
                )
            }
        }

        VerticalSpacer(Spacing.MEDIUM)
    }
}

private enum class ShortcutFontStyleTarget {
    TITLE,
    SUBTITLE,
}

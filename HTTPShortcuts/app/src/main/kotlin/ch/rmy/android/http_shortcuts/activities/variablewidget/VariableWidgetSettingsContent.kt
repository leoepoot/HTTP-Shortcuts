package ch.rmy.android.http_shortcuts.activities.variablewidget

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight as ComposeFontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.rmy.android.framework.utils.FilePickerUtil
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.components.ColorPickerDialog
import ch.rmy.android.http_shortcuts.components.FontSize
import ch.rmy.android.http_shortcuts.components.FontStyleDialog
import ch.rmy.android.http_shortcuts.components.FontStyleSummary
import ch.rmy.android.http_shortcuts.components.SelectDialog
import ch.rmy.android.http_shortcuts.components.SelectDialogEntry
import ch.rmy.android.http_shortcuts.components.SelectionField
import ch.rmy.android.http_shortcuts.components.SettingsButton
import ch.rmy.android.http_shortcuts.components.SettingsGroup
import ch.rmy.android.http_shortcuts.components.Spacing
import ch.rmy.android.http_shortcuts.components.TopSelectionField
import ch.rmy.android.http_shortcuts.components.VerticalSpacer
import ch.rmy.android.http_shortcuts.components.WidgetBackgroundPreview
import ch.rmy.android.http_shortcuts.data.domains.shortcuts.ShortcutId
import ch.rmy.android.http_shortcuts.data.domains.variables.GlobalVariableId
import ch.rmy.android.http_shortcuts.data.enums.FontWeight
import ch.rmy.android.http_shortcuts.data.enums.PaddingType
import ch.rmy.android.http_shortcuts.data.enums.SubtitlePosition
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType
import ch.rmy.android.http_shortcuts.icons.EditImageContract
import ch.rmy.android.http_shortcuts.utils.ColorUtil.colorIntWithAlphaToHexString
import ch.rmy.android.http_shortcuts.widget.WidgetConstants

@Composable
fun VariableWidgetSettingsContent(
    viewState: VariableWidgetSettingsViewState,
    onVariableSelected: (GlobalVariableId?) -> Unit,
    onTitleChanged: (String) -> Unit,
    onBackgroundChanged: (WidgetBackgroundType?) -> Unit,
    onBackgroundImagePicked: (Uri) -> Unit,
    onShortcutSelected: (ShortcutId?) -> Unit,
    onTitleSizeChanged: (Float) -> Unit,
    onTitleColorChanged: (Int) -> Unit,
    onTitleFontWeightChanged: (FontWeight) -> Unit,
    onValueSizeChanged: (Float) -> Unit,
    onValueColorChanged: (Int) -> Unit,
    onValueFontWeightChanged: (FontWeight) -> Unit,
    onUnitChanged: (String) -> Unit,
    onUnitSizeChanged: (Float) -> Unit,
    onUnitColorChanged: (Int) -> Unit,
    onUnitFontWeightChanged: (FontWeight) -> Unit,
    onSubtitleTextChanged: (String) -> Unit,
    onSubtitlePositionChanged: (SubtitlePosition) -> Unit,
    onSubtitleSizeChanged: (Float) -> Unit,
    onSubtitleColorChanged: (Int) -> Unit,
    onSubtitleFontWeightChanged: (FontWeight) -> Unit,
    onPaddingChanged: (PaddingType) -> Unit,
) {
    var styleDialogTarget by remember { mutableStateOf<VariableFontStyleTarget?>(null) }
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

    if (viewState.selectableVariables.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.empty_state_variable_widget, stringResource(R.string.variable_type_constant)),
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
            title = stringResource(R.string.label_variable_widget_select_variable),
            selectedKey = viewState.selectedVariable?.variableId,
            items = buildList {
                if (viewState.selectableVariables.none { it.variableId == viewState.selectedVariable?.variableId }) {
                    add(null to "---")
                }
                viewState.selectableVariables.forEach { variable ->
                    add(variable.variableId to variable.variableKey)
                }
            },
            onItemSelected = onVariableSelected,
        )

        VerticalSpacer(18.dp)

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_appearance),
            titleBottomPadding = 18.dp,
        ) {
            BackgroundSelector(
                background = viewState.background,
                onNoneSelected = { onBackgroundChanged(null) },
                onColorSelected = { colorInt -> onBackgroundChanged(WidgetBackgroundType.Color(colorInt)) },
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
            title = stringResource(R.string.label_widget_section_main_content),
            titleBottomPadding = 18.dp,
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                label = { Text(stringResource(R.string.label_variable_widget_title)) },
                value = viewState.title,
                onValueChange = onTitleChanged,
                maxLines = 2,
            )

            SettingsButton(
                title = stringResource(R.string.label_widget_title_style),
                subtitleContent = { FontStyleSummary(viewState.titleColor, viewState.titleSize, viewState.titleFontWeight) },
                icon = painterResource(R.drawable.outline_palette_24),
                onClick = { styleDialogTarget = VariableFontStyleTarget.TITLE },
            )

            VerticalSpacer(18.dp)
            HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.MEDIUM))
            VerticalSpacer(18.dp)

            SettingsButton(
                title = stringResource(R.string.label_widget_value_style),
                subtitleContent = { FontStyleSummary(viewState.valueColor, viewState.valueSize, viewState.valueFontWeight) },
                icon = painterResource(R.drawable.outline_palette_24),
                onClick = { styleDialogTarget = VariableFontStyleTarget.VALUE },
            )

            VerticalSpacer(18.dp)
            HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.MEDIUM))
            VerticalSpacer(18.dp)

            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                label = { Text(stringResource(R.string.label_widget_unit)) },
                value = viewState.unit,
                onValueChange = onUnitChanged,
                singleLine = true,
            )

            SettingsButton(
                title = stringResource(R.string.label_widget_unit_style),
                subtitleContent = { FontStyleSummary(viewState.unitColor, viewState.unitSize, viewState.unitFontWeight) },
                icon = painterResource(R.drawable.outline_palette_24),
                onClick = { styleDialogTarget = VariableFontStyleTarget.UNIT },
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
                onClick = { styleDialogTarget = VariableFontStyleTarget.SUBTITLE },
            )

            SelectionField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                title = stringResource(R.string.label_widget_subtitle_position),
                selectedKey = viewState.subtitlePosition,
                items = SubtitlePosition.entries.map { position ->
                    position to stringResource(
                        when (position) {
                            SubtitlePosition.TOP_END -> R.string.label_widget_subtitle_position_top_end
                            SubtitlePosition.BOTTOM_END -> R.string.label_widget_subtitle_position_bottom_end
                        }
                    )
                },
                onItemSelected = onSubtitlePositionChanged,
                enabled = viewState.subtitleText.isNotEmpty(),
            )
        }

        VerticalSpacer(24.dp)
        HorizontalDivider()

        SettingsGroup(
            title = stringResource(R.string.label_widget_section_action),
            titleBottomPadding = 18.dp,
        ) {
            SelectionField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.MEDIUM),
                title = stringResource(R.string.label_variable_widget_select_shortcut),
                selectedKey = viewState.shortcutId,
                items = buildList {
                    add(null to stringResource(R.string.label_variable_widget_no_trigger))
                    viewState.selectableShortcuts.forEach { shortcut ->
                        add(shortcut.shortcutId to shortcut.name)
                    }
                },
                onItemSelected = onShortcutSelected,
            )
        }

        styleDialogTarget?.let { target ->
            when (target) {
                VariableFontStyleTarget.TITLE -> FontStyleDialog(
                    title = stringResource(R.string.label_widget_title_style),
                    color = viewState.titleColor,
                    size = viewState.titleSize,
                    weight = viewState.titleFontWeight,
                    onColorChanged = onTitleColorChanged,
                    onSizeChanged = onTitleSizeChanged,
                    onWeightChanged = onTitleFontWeightChanged,
                    onDismiss = { styleDialogTarget = null },
                )
                VariableFontStyleTarget.VALUE -> FontStyleDialog(
                    title = stringResource(R.string.label_widget_value_style),
                    color = viewState.valueColor,
                    size = viewState.valueSize,
                    weight = viewState.valueFontWeight,
                    onColorChanged = onValueColorChanged,
                    onSizeChanged = onValueSizeChanged,
                    onWeightChanged = onValueFontWeightChanged,
                    onDismiss = { styleDialogTarget = null },
                )
                VariableFontStyleTarget.UNIT -> FontStyleDialog(
                    title = stringResource(R.string.label_widget_unit_style),
                    color = viewState.unitColor,
                    size = viewState.unitSize,
                    weight = viewState.unitFontWeight,
                    onColorChanged = onUnitColorChanged,
                    onSizeChanged = onUnitSizeChanged,
                    onWeightChanged = onUnitFontWeightChanged,
                    onDismiss = { styleDialogTarget = null },
                )
                VariableFontStyleTarget.SUBTITLE -> FontStyleDialog(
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

private enum class VariableFontStyleTarget {
    TITLE,
    VALUE,
    UNIT,
    SUBTITLE,
}

private enum class BackgroundMode {
    NONE,
    COLOR,
    IMAGE,
}

@Composable
private fun BackgroundSelector(
    background: WidgetBackgroundType?,
    onNoneSelected: () -> Unit,
    onColorSelected: (Int) -> Unit,
    onPickImage: () -> Unit,
) {
    var mode by remember(background) {
        mutableStateOf(
            when (background) {
                null -> BackgroundMode.NONE
                WidgetBackgroundType.None -> BackgroundMode.NONE
                is WidgetBackgroundType.Color -> BackgroundMode.COLOR
                is WidgetBackgroundType.Image -> BackgroundMode.IMAGE
            }
        )
    }
    var modeDialogVisible by remember { mutableStateOf(false) }
    var colorDialogVisible by remember { mutableStateOf(false) }

    val valueLabel = when (mode) {
        BackgroundMode.NONE -> stringResource(R.string.label_widget_background_mode_none)
        BackgroundMode.COLOR -> stringResource(R.string.label_widget_background_mode_color)
        BackgroundMode.IMAGE -> stringResource(R.string.label_widget_background_mode_image)
    }
    val detail = when (val current = background) {
        is WidgetBackgroundType.Color -> "#${current.color.colorIntWithAlphaToHexString()}"
        is WidgetBackgroundType.Image -> current.fileName
        WidgetBackgroundType.None -> null
        null -> null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.MEDIUM)
            .clickableWithRipple { modeDialogVisible = true },
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.MEDIUM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (mode == BackgroundMode.NONE) {
                WidgetBackgroundPreview(background)
            } else {
                BackgroundEditFrame(
                    background = background,
                    onClick = {
                        when (mode) {
                            BackgroundMode.COLOR -> colorDialogVisible = true
                            BackgroundMode.IMAGE -> onPickImage()
                            BackgroundMode.NONE -> Unit
                        }
                    },
                )
            }
            Spacer(Modifier.width(Spacing.MEDIUM))
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.label_widget_background),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = ComposeFontWeight.Medium,
                        fontSize = 18.sp,
                    ),
                )
                if (detail != null) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.outline_arrow_drop_down_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (modeDialogVisible) {
        SelectDialog(
            title = stringResource(R.string.label_widget_background),
            onDismissRequest = { modeDialogVisible = false },
        ) { horizontalPadding ->
            SelectDialogEntry(
                horizontalPadding = horizontalPadding,
                label = stringResource(R.string.label_widget_background_mode_none),
                checked = mode == BackgroundMode.NONE,
                useRadios = true,
                onClick = {
                    mode = BackgroundMode.NONE
                    modeDialogVisible = false
                    onNoneSelected()
                },
            )
            SelectDialogEntry(
                horizontalPadding = horizontalPadding,
                label = stringResource(R.string.label_widget_background_mode_color),
                checked = mode == BackgroundMode.COLOR,
                useRadios = true,
                onClick = {
                    mode = BackgroundMode.COLOR
                    modeDialogVisible = false
                },
            )
            SelectDialogEntry(
                horizontalPadding = horizontalPadding,
                label = stringResource(R.string.label_widget_background_mode_image),
                checked = mode == BackgroundMode.IMAGE,
                useRadios = true,
                onClick = {
                    mode = BackgroundMode.IMAGE
                    modeDialogVisible = false
                },
            )
        }
    }

    if (colorDialogVisible) {
        ColorPickerDialog(
            initialColor = (background as? WidgetBackgroundType.Color)?.color,
            withAlpha = true,
            onColorSelected = { color ->
                colorDialogVisible = false
                onColorSelected(color)
            },
            onDismissRequested = { colorDialogVisible = false },
        )
    }
}

@Composable
private fun BackgroundEditFrame(
    background: WidgetBackgroundType?,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    Column(
        modifier = Modifier
            .size(width = 60.dp, height = 79.dp)
            .clip(shape)
            .background(Color(0xFF9CCBFA), shape)
            .clickableWithRipple(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(3.dp))
        WidgetBackgroundPreview(background)
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.label_widget_background_click_to_select),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color(0xFF353439),
            modifier = Modifier.padding(bottom = 5.dp),
        )
    }
}

@Composable
private fun Modifier.clickableWithRipple(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(),
            onClick = onClick,
        )
    )

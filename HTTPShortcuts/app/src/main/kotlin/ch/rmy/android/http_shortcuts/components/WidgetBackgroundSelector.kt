package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType
import ch.rmy.android.http_shortcuts.utils.ColorUtil.colorIntWithAlphaToHexString

private enum class BackgroundMode {
    NONE,
    COLOR,
    IMAGE,
}

@Composable
fun WidgetBackgroundSelector(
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

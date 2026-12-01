package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.data.enums.FontWeight as WidgetFontWeight

@Composable
fun FontStyleDialog(
    title: String,
    color: Int,
    size: Float,
    weight: WidgetFontWeight,
    onColorChanged: (Int) -> Unit,
    onSizeChanged: (Float) -> Unit,
    onWeightChanged: (WidgetFontWeight) -> Unit,
    onDismiss: () -> Unit,
) {
    var colorPickerVisible by remember { mutableStateOf(false) }

    AlertDialog(
        modifier = Modifier.padding(Spacing.MEDIUM),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        containerColor = Color(0xFF2A292E),
        titleContentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 0.dp),
        textContentPadding = PaddingValues(start = 0.dp, top = 18.dp, end = 0.dp, bottom = 0.dp),
        title = {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFC2C7CE),
            )
        },
        text = {
            FontStylePanel(
                color = color,
                onColorButtonClicked = { colorPickerVisible = true },
                size = size,
                onSizeChanged = onSizeChanged,
                weight = weight,
                onWeightChanged = onWeightChanged,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.dialog_apply),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9CCBFA),
                )
            }
        },
    )

    if (colorPickerVisible) {
        ColorPickerDialog(
            initialColor = color,
            withAlpha = true,
            onColorSelected = { newColor ->
                onColorChanged(newColor)
                colorPickerVisible = false
            },
            onDismissRequested = { colorPickerVisible = false },
        )
    }
}

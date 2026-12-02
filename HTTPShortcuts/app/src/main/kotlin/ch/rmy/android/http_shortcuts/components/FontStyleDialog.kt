package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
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
import androidx.compose.ui.window.Dialog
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.padding(Spacing.MEDIUM),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF2A292E),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFC2C7CE),
                )
                FontStylePanel(
                    modifier = Modifier.padding(top = 18.dp),
                    color = color,
                    onColorButtonClicked = { colorPickerVisible = true },
                    size = size,
                    onSizeChanged = onSizeChanged,
                    weight = weight,
                    onWeightChanged = onWeightChanged,
                )
                Spacer(Modifier.height(28.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.dialog_apply),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9CCBFA),
                        )
                    }
                }
            }
        }
    }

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

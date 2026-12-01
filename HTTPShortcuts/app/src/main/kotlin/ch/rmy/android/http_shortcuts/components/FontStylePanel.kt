package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight as ComposeFontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.data.enums.FontWeight
import ch.rmy.android.http_shortcuts.utils.ColorUtil.colorIntWithAlphaToHexString
import ch.rmy.android.http_shortcuts.widget.WidgetConstants

private val PanelHorizontalPadding = 24.dp
private val AccentColor = Color(0xFF9CCBFA)
private val TextPrimaryColor = Color(0xFFE2E2E4)
private val TextSecondaryColor = Color(0xFFE1E2E4)
private val TextLabelColor = Color(0xFFC3C6CC)
private val DividerColor = Color(0xFF43474C)

@Composable
fun FontStylePanel(
    color: Int,
    onColorButtonClicked: () -> Unit,
    size: Float,
    onSizeChanged: (Float) -> Unit,
    weight: FontWeight,
    onWeightChanged: (FontWeight) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PanelHorizontalPadding),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onColorButtonClicked)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White),
            ) {
                TransparencyCheckerboard(Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(color)),
                )
            }
            Spacer(Modifier.width(24.dp))
            Column {
                Text(
                    text = stringResource(R.string.label_widget_text_color),
                    fontSize = 12.sp,
                    color = TextLabelColor,
                )
                Text(
                    text = String.format("#%08X", color),
                    fontSize = 16.sp,
                    fontWeight = ComposeFontWeight.Medium,
                    color = TextPrimaryColor,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DividerColor),
        )
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.label_widget_text_size),
                fontSize = 16.sp,
                color = TextSecondaryColor,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "·",
                fontSize = 16.sp,
                color = TextSecondaryColor,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = formatSize(size),
                fontSize = 16.sp,
                fontWeight = ComposeFontWeight.SemiBold,
                color = AccentColor,
            )
        }
        Spacer(Modifier.height(11.dp))

        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = size,
            onValueChange = { onSizeChanged(snapFontSize(it)) },
            valueRange = WidgetConstants.FONT_SIZE_MIN..WidgetConstants.FONT_SIZE_MAX,
            steps = ((WidgetConstants.FONT_SIZE_MAX - WidgetConstants.FONT_SIZE_MIN) / WidgetConstants.FONT_SIZE_STEP).toInt() - 1,
        )
        Spacer(Modifier.height(18.dp))

        SelectionField(
            title = stringResource(R.string.label_widget_text_weight),
            selectedKey = weight,
            items = FontWeight.entries.map { it to stringResource(it.labelRes) },
            onItemSelected = onWeightChanged,
        )
    }
}

internal fun formatSize(size: Float): String =
    "${snapFontSize(size).roundToInt()}SP"

private fun snapFontSize(value: Float): Float {
    val snapped = (value / WidgetConstants.FONT_SIZE_STEP).roundToInt() * WidgetConstants.FONT_SIZE_STEP
    return snapped.coerceIn(WidgetConstants.FONT_SIZE_MIN, WidgetConstants.FONT_SIZE_MAX)
}

@Composable
fun FontStyleColorDot(
    color: Int,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(shape),
    ) {
        TransparencyCheckerboard(Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(color)),
        )
    }
}

@Composable
fun FontStyleSummary(
    color: Int,
    size: Float,
    weight: FontWeight,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatSize(size),
            color = AccentColor,
        )
        Text(" · ")
        Text(stringResource(weight.labelRes))
        Text(" · ")
        FontStyleColorDot(color)
        Spacer(Modifier.width(Spacing.TINY))
        Text("#${color.colorIntWithAlphaToHexString()}")
    }
}

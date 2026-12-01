package ch.rmy.android.http_shortcuts.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.rmy.android.http_shortcuts.data.enums.WidgetBackgroundType
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import java.io.File

@Composable
fun WidgetBackgroundPreview(
    background: WidgetBackgroundType?,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    cornerRadius: Dp = 18.dp,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        TransparencyCheckerboard(Modifier.fillMaxSize())
        when (background) {
            WidgetBackgroundType.None -> Unit
            is WidgetBackgroundType.Color -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(background.color)),
                )
            }
            is WidgetBackgroundType.Image -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(context.filesDir, background.fileName))
                        .build(),
                    contentDescription = null,
                    imageLoader = remember(context) { ImageLoader(context) },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            null -> Unit
        }
    }
}

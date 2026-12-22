package org.openui.calculator.ui.components

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.widget.ImageView
import android.widget.VideoView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.openui.calculator.data.BackgroundKind
import org.openui.calculator.ui.theme.DesignTokens

/**
 * Wallpaper layer for photos / animated GIFs / looping videos. Picked through
 * the system document picker, so the app needs no storage permission.
 */
@Composable
fun BackgroundLayer(
    kind: BackgroundKind,
    uri: String?,
    design: DesignTokens,
    modifier: Modifier = Modifier,
) {
    val gradient = design.backgroundGradient
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (gradient.size > 1) {
                    Brush.verticalGradient(gradient)
                } else {
                    Brush.verticalGradient(listOf(design.background, design.background))
                },
            ),
    ) {
        if (kind != BackgroundKind.None && uri != null) {
            when (kind) {
                BackgroundKind.Image -> ImageWallpaper(uri)
                BackgroundKind.Gif -> GifWallpaper(uri)
                BackgroundKind.Video -> VideoWallpaper(uri)
                BackgroundKind.None -> Unit
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        (if (design.isDark) Color.Black else Color.White)
                            .copy(alpha = design.scrimAlpha),
                    ),
            )
        }
        if (design.dotGrid) {
            DotGrid(color = design.textPrimary.copy(alpha = 0.10f))
        }
    }
}

@Composable
private fun ImageWallpaper(uri: String) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { decodeSampledBitmap(context, uri) }.getOrNull()
        }
    }
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

private fun decodeSampledBitmap(context: android.content.Context, uri: String): ImageBitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > 1440 || bounds.outHeight / sample > 2560) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return resolver.openInputStream(Uri.parse(uri))?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
    }
}

@Composable
private fun GifWallpaper(uri: String) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val drawable = ImageDecoder.decodeDrawable(
                            ImageDecoder.createSource(context.contentResolver, Uri.parse(uri)),
                        )
                        if (drawable is AnimatedImageDrawable) {
                            drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                        setImageDrawable(drawable)
                    } else {
                        val bitmap = context.contentResolver.openInputStream(Uri.parse(uri))?.use {
                            BitmapFactory.decodeStream(it)
                        }
                        setImageDrawable(bitmap?.let { BitmapDrawable(ctx.resources, it) })
                    }
                }
            }
        },
        onRelease = { it.setImageDrawable(null) },
    )
}

@Composable
private fun VideoWallpaper(uri: String) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(Uri.parse(uri))
                setOnPreparedListener { player ->
                    player.isLooping = true
                    player.setVolume(0f, 0f)
                    start()
                }
            }
        },
        update = { view ->
            if (!view.isPlaying) {
                runCatching { view.start() }
            }
        },
        onRelease = { view ->
            runCatching { view.stopPlayback() }
        },
    )
}

@Composable
private fun DotGrid(color: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val step = 28.dp.toPx()
        val radius = 1.1.dp.toPx()
        var x = step / 2f
        while (x < size.width) {
            var y = step / 2f
            while (y < size.height) {
                drawCircle(color = color, radius = radius, center = Offset(x, y))
                y += step
            }
            x += step
        }
    }
}

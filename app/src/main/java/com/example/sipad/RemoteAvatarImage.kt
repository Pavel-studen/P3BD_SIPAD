package com.example.sipad

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.sipad.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request

private object AvatarBitmapCache {
    private val cache = LruCache<String, Bitmap>(24)

    fun get(url: String): Bitmap? = cache.get(url)
    fun put(url: String, bitmap: Bitmap) {
        cache.put(url, bitmap)
    }
}

@Composable
fun RemoteAvatarImage(
    rawUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val resolvedUrl = remember(rawUrl) { RetrofitClient.resolveBackendUrl(rawUrl) }
    var bitmap by remember(resolvedUrl) {
        mutableStateOf(resolvedUrl?.let { AvatarBitmapCache.get(it) })
    }

    LaunchedEffect(resolvedUrl) {
        if (resolvedUrl == null) {
            bitmap = null
            return@LaunchedEffect
        }
        val cached = AvatarBitmapCache.get(resolvedUrl)
        if (cached != null) {
            bitmap = cached
            return@LaunchedEffect
        }

        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder().url(resolvedUrl).build()
                RetrofitClient.okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val bytes = response.body?.bytes() ?: return@use null
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            }.getOrNull()
        }

        if (loaded != null) {
            AvatarBitmapCache.put(resolvedUrl, loaded)
            bitmap = loaded
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            fallback()
        }
    }
}

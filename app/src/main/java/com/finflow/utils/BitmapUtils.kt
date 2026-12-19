package com.finflow.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object BitmapUtils {
    const val DEFAULT_MAX_DIMENSION_PX = 1280
    const val DEFAULT_JPEG_QUALITY = 80

    fun uriToBitmap(context: Context, uri: Uri?): Bitmap? {
        if (uri == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val src = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(src) { decoder, _, _ -> decoder.isMutableRequired = true }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        }.getOrNull()
    }

    fun downscaleBitmap(
        source: Bitmap,
        maxDimension: Int = DEFAULT_MAX_DIMENSION_PX
    ): Bitmap {
        val longestSide = max(source.width, source.height)
        if (longestSide <= maxDimension) return source

        val scale = maxDimension.toFloat() / longestSide.toFloat()
        val targetWidth = (source.width * scale).roundToInt().coerceAtLeast(1)
        val targetHeight = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }

    fun compressToJpegBytes(
        source: Bitmap,
        quality: Int = DEFAULT_JPEG_QUALITY
    ): ByteArray {
        val outputStream = ByteArrayOutputStream()
        source.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return outputStream.toByteArray()
    }

    fun compressToJpegBitmap(
        source: Bitmap,
        quality: Int = DEFAULT_JPEG_QUALITY
    ): Bitmap {
        val jpegBytes = compressToJpegBytes(source, quality)
        return BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size) ?: source
    }
}


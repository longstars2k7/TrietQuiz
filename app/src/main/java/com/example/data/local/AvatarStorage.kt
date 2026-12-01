package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AvatarStorage {

    private const val MAX_DIMENSION = 512
    private const val FILE_PREFIX = "user_avatar_"

    suspend fun saveAvatarFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver

            // 1. Read EXIF orientation if available
            val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
                try {
                    when (ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } catch (_: Throwable) {
                    0f
                }
            } ?: 0f

            // 2. Decode bounds
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > MAX_DIMENSION * 2 ||
                bounds.outHeight / sampleSize > MAX_DIMENSION * 2
            ) {
                sampleSize *= 2
            }

            // 3. Decode bitmap
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            // 4. Rotate & scale neatly
            val rotated = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true).also {
                    if (it != rawBitmap) rawBitmap.recycle()
                }
            } else {
                rawBitmap
            }

            val scale = minOf(
                MAX_DIMENSION.toFloat() / rotated.width.toFloat(),
                MAX_DIMENSION.toFloat() / rotated.height.toFloat(),
                1f
            )
            val finalBitmap = if (scale < 1f) {
                val targetW = (rotated.width * scale).toInt().coerceAtLeast(1)
                val targetH = (rotated.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
                    if (it != rotated) rotated.recycle()
                }
            } else {
                rotated
            }

            // 5. Clean previous avatar files and write fresh file
            context.filesDir.listFiles { file ->
                file.name.startsWith(FILE_PREFIX) && file.name.endsWith(".jpg")
            }?.forEach { it.delete() }

            val outFile = File(context.filesDir, "${FILE_PREFIX}${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            finalBitmap.recycle()

            outFile.absolutePath
        } catch (_: Throwable) {
            null
        }
    }

    fun clearAvatarFiles(context: Context) {
        context.filesDir.listFiles { file ->
            file.name.startsWith(FILE_PREFIX) && file.name.endsWith(".jpg")
        }?.forEach { it.delete() }
    }
}

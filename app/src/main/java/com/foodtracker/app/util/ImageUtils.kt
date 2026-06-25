package com.foodtracker.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageUtils {

    private const val IMAGE_DIR = "food_images"
    private const val MAX_IMAGE_SIZE = 1024

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        val dir = File(context.filesDir, IMAGE_DIR)
        if (!dir.exists()) dir.mkdirs()

        val filename = "${UUID.randomUUID()}.jpg"
        val file = File(dir, filename)

        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val scaledBitmap = scaleBitmap(bitmap, MAX_IMAGE_SIZE)
            val fos = FileOutputStream(file)
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            fos.close()

            if (scaledBitmap != bitmap) scaledBitmap.recycle()
            bitmap?.recycle()

            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun deleteImage(path: String?) {
        path?.let {
            try {
                File(it).delete()
            } catch (_: Exception) { }
        }
    }

    private fun scaleBitmap(bitmap: Bitmap?, maxSize: Int): Bitmap {
        if (bitmap == null) return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxSize && height <= maxSize) return bitmap

        val ratio = minOf(maxSize.toFloat() / width, maxSize.toFloat() / height)
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}

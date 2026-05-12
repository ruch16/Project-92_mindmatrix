package com.kaushalya.karnataka.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QrCodeEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val QR_DIR     = "qr_codes"
        const val QR_SIZE_PX = 800
        const val LOGO_RATIO = 0.22f

        fun deepLinkUri(workerId: String) = "kaushalya://worker/$workerId"
    }

    fun generateAndSave(workerId: String): Result<String> = runCatching {
        val bitmap   = generateBitmap(deepLinkUri(workerId))
        val overlaid = overlayLogo(bitmap)
        saveBitmap(workerId, overlaid)
    }

    private fun generateBitmap(content: String): Bitmap {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET   to "UTF-8",
            EncodeHintType.MARGIN          to 2,
            EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H
        )
        val matrix: BitMatrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, QR_SIZE_PX, QR_SIZE_PX, hints)
        val bmp = Bitmap.createBitmap(QR_SIZE_PX, QR_SIZE_PX, Bitmap.Config.ARGB_8888)
        for (x in 0 until QR_SIZE_PX)
            for (y in 0 until QR_SIZE_PX)
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        return bmp
    }

    private fun overlayLogo(qr: Bitmap): Bitmap {
        val result = qr.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(result)
        try {
            val rawLogo    = BitmapFactory.decodeStream(context.assets.open("qr_logo.png"))
            val logoSize   = (QR_SIZE_PX * LOGO_RATIO).toInt()
            val scaledLogo = Bitmap.createScaledBitmap(rawLogo, logoSize, logoSize, true)
            val left = (QR_SIZE_PX - logoSize) / 2f
            val top  = (QR_SIZE_PX - logoSize) / 2f
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            val pad   = logoSize * 0.1f
            canvas.drawRect(left - pad, top - pad, left + logoSize + pad, top + logoSize + pad, paint)
            canvas.drawBitmap(scaledLogo, left, top, null)
            scaledLogo.recycle()
            rawLogo.recycle()
        } catch (_: Exception) { /* asset optional in debug */ }
        return result
    }

    private fun saveBitmap(workerId: String, bitmap: Bitmap): String {
        val dir  = File(context.filesDir, QR_DIR).apply { mkdirs() }
        val file = File(dir, "qr_$workerId.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.absolutePath
    }

    fun getQrFile(workerId: String): File? =
        File(context.filesDir, "$QR_DIR/qr_$workerId.png").takeIf { it.exists() }

    fun deleteQr(workerId: String) {
        File(context.filesDir, "$QR_DIR/qr_$workerId.png").delete()
    }
}

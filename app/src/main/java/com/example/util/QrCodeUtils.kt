package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter

object QrCodeUtils {

    private const val INVITE_PREFIX = "casareva://invite/"
    private const val LEGACY_CASAMORIVA_PREFIX = "casamoriva://invite/"
    private const val LEGACY_ATELIER_PREFIX = "atelier://invite/"

    fun buildInvitePayload(inviteCode: String): String = "$INVITE_PREFIX${inviteCode.trim().uppercase()}"

    fun parseInvitePayload(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val code = when {
            trimmed.startsWith(INVITE_PREFIX, ignoreCase = true) ->
                trimmed.substringAfter(INVITE_PREFIX).trim()
            trimmed.startsWith(LEGACY_CASAMORIVA_PREFIX, ignoreCase = true) ->
                trimmed.substringAfter(LEGACY_CASAMORIVA_PREFIX).trim()
            trimmed.startsWith(LEGACY_ATELIER_PREFIX, ignoreCase = true) ->
                trimmed.substringAfter(LEGACY_ATELIER_PREFIX).trim()
            else -> trimmed
        }
        val cleaned = code.uppercase().filter { it.isLetterOrDigit() }
        return if (cleaned.length in 6..12) cleaned else null
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        return runCatching {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bitmap.setPixel(
                        x,
                        y,
                        if (matrix.get(x, y)) Color.rgb(31, 36, 33) else Color.rgb(250, 246, 240)
                    )
                }
            }
            bitmap
        }.getOrNull()
    }

    fun decodeInviteFromImageUri(context: Context, uri: Uri): String? {
        return runCatching {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = stream.use { BitmapFactory.decodeStream(it) } ?: return null
            val scaled = if (bitmap.width > 900 || bitmap.height > 900) {
                val ratio = minOf(900f / bitmap.width, 900f / bitmap.height)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * ratio).toInt().coerceAtLeast(1),
                    (bitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                bitmap
            }
            val pixels = IntArray(scaled.width * scaled.height)
            scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
            val source = RGBLuminanceSource(scaled.width, scaled.height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val result = MultiFormatReader().decode(binaryBitmap)
            parseInvitePayload(result.text)
        }.getOrNull()
    }
}

package com.kaushalya.karnataka.util

import com.journeyapps.barcodescanner.ScanOptions

object QrScannerUtil {
    fun buildOptions(): ScanOptions = ScanOptions().apply {
        setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        setPrompt("ಕೌಶಲ್ಯ QR ಕೋಡ್ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ")
        setBeepEnabled(true)
        setOrientationLocked(false)
        setBarcodeImageEnabled(false)
    }

    fun parseWorkerIdFromScan(scannedContent: String?): String? {
        if (scannedContent == null) return null
        val prefix = "kaushalya://worker/"
        return if (scannedContent.startsWith(prefix))
            scannedContent.removePrefix(prefix).takeIf { it.isNotBlank() }
        else null
    }
}

package com.kaushalya.karnataka.data.db.entity

enum class PriceUnit(val displayEn: String, val displayKn: String) {
    PER_HOUR("Per Hour", "ಪ್ರತಿ ಗಂಟೆ"),
    PER_DAY("Per Day", "ಪ್ರತಿ ದಿನ"),
    PER_JOB("Per Job", "ಪ್ರತಿ ಕೆಲಸ"),
    PER_UNIT("Per Unit", "ಪ್ರತಿ ಘಟಕ"),
    NEGOTIABLE("Negotiable", "ಮಾತುಕತೆಯ ಮೇಲೆ")
}

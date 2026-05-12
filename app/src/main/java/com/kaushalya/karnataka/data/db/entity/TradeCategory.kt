package com.kaushalya.karnataka.data.db.entity

enum class TradeCategory(val displayEn: String, val displayKn: String) {
    CARPENTER("Carpenter", "ಬಡಗಿ"),
    PLUMBER("Plumber", "ಪ್ಲಂಬರ್"),
    ELECTRICIAN("Electrician", "ವಿದ್ಯುತ್ ತಜ್ಞ"),
    PAINTER("Painter", "ಚಿತ್ರಕಾರ"),
    MASON("Mason", "ರಾಜಗಾರ"),
    TAILOR("Tailor", "ಹೊಲಿಗೆಯವರು"),
    MECHANIC("Mechanic", "ಮೆಕ್ಯಾನಿಕ್"),
    WELDER("Welder", "ವೆಲ್ಡರ್"),
    BEAUTICIAN("Beautician", "ಸೌಂದರ್ಯ ತಜ್ಞ"),
    COOK("Cook", "ಅಡಿಗೆಯವರು"),
    FARMER("Farmer", "ರೈತ"),
    OTHER("Other", "ಇತರ")
}

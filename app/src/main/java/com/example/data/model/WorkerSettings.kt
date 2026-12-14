package com.example.data.model

enum class AppLanguage(val code: String) {
    BENGALI("bn"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BENGALI
    }
}

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val labelEn: String,
    val labelBn: String
)

object ExpatCurrencies {
    val presets = listOf(
        CurrencyOption("EUR", "€", "Euro (Cyprus / EU)", "ইউরো - সাইপ্রাস / ইউরোপ (€)"),
        CurrencyOption("GBP", "£", "British Pound", "ব্রিটিশ পাউন্ড (£)"),
        CurrencyOption("USD", "$", "US Dollar", "ইউএস ডলার ($)"),
        CurrencyOption("SAR", "SAR", "Saudi Riyal", "সৌদি রিয়াল (SAR)"),
        CurrencyOption("AED", "AED", "UAE Dirham", "দুবাই দিরহাম (AED)"),
        CurrencyOption("MYR", "RM", "Malaysian Ringgit", "মালয়েশিয়ান রিংগিত (RM)"),
        CurrencyOption("QAR", "QAR", "Qatari Riyal", "কাতারি রিয়াল (QAR)"),
        CurrencyOption("KWD", "KWD", "Kuwaiti Dinar", "কুয়েতি দিনার (KWD)"),
        CurrencyOption("OMR", "OMR", "Omani Rial", "ওমানি রিয়াল (OMR)"),
        CurrencyOption("BHD", "BHD", "Bahraini Dinar", "বাহরাইন দিনার (BHD)"),
        CurrencyOption("SGD", "S$", "Singapore Dollar", "সিঙ্গাপুর ডলার (S$)"),
        CurrencyOption("KRW", "₩", "South Korean Won", "কোরিয়ান ওন (₩)"),
        CurrencyOption("JPY", "¥", "Japanese Yen", "জাপানিজ ইয়েন (¥)"),
        CurrencyOption("BDT", "৳", "Bangladeshi Taka", "বাংলাদেশি টাকা (৳)")
    )
}

data class WorkerSettings(
    val currencyCode: String = "EUR",
    val currencySymbol: String = "€",
    val defaultRegularHourlyRate: Double = 8.0,
    val defaultOvertimeHourlyRate: Double = 12.0,
    val useOvertimeMultiplier: Boolean = true,
    val overtimeMultiplier: Double = 1.5,
    val standardDailyHours: Double = 8.0,
    val defaultStartMinutes: Int = 8 * 60,
    val defaultEndMinutes: Int = 17 * 60,
    val defaultBreakMinutes: Int = 60,
    val language: AppLanguage = AppLanguage.BENGALI,
    val workerName: String = "",
    val companyName: String = "",
    val monthlyTargetIncome: Double = 0.0,
    val bdtExchangeRate: Double = 0.0
) {
    val effectiveOvertimeRate: Double
        get() = if (useOvertimeMultiplier) {
            defaultRegularHourlyRate * overtimeMultiplier
        } else {
            defaultOvertimeHourlyRate
        }
}

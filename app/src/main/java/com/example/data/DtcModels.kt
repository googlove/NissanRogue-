package com.example.data

import com.example.obd.DtcStatus

enum class DtcCategory(val labelUk: String) {
    POWERTRAIN_ENGINE("Двигун та паливна"),
    CVT_TRANSMISSION("Варіатор Xtronic CVT"),
    ABS_AWD_CHASSIS("Гальма / ABS / AWD"),
    BODY_SAFETY("Кузов та безпека"),
    CAN_NETWORK("Шина CAN / Зв'язок")
}

enum class DtcSeverity(val labelUk: String, val sortWeight: Int) {
    CRITICAL("Критична", 3),
    WARNING("Середня", 2),
    INFO("Інформаційна", 1)
}

enum class Driveability(val labelUk: String, val adviceUk: String) {
    DO_NOT_DRIVE(
        "Не рухатись",
        "Зупиніться у безпечному місці та скористайтесь евакуатором, щоб уникнути дорогого ремонту."
    ),
    CAUTION_SERVICE(
        "Обережно до СТО",
        "Рух можливий на низьких обертах без різких прискорень. Заплануйте візит на СТО найближчим часом."
    ),
    SAFE_TO_DRIVE(
        "Можна їхати",
        "Безпосередньої загрози безпеці немає, але рекомендується перевірити систему під час планового ТО."
    )
}

data class DtcDefinition(
    val code: String,
    val titleUk: String,
    val technicalTitleEn: String,
    val category: DtcCategory,
    val severity: DtcSeverity,
    val driveability: Driveability,
    val ecuModuleUk: String,
    val applicableGenerations: String,
    val plainExplanationUk: String,
    val symptomsUk: List<String>,
    val rogueCausesUk: List<String>,
    val recommendedStepsUk: List<String>,
    val isManufacturerSpecific: Boolean = false
)

data class DecodedDtc(
    val definition: DtcDefinition,
    val status: DtcStatus
) {
    val code: String get() = definition.code
}

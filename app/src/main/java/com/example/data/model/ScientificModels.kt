package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class EarthLayerId(
    val id: String,
    val persianName: String,
    val englishName: String,
    val innerRadiusNorm: Float,
    val outerRadiusNorm: Float,
) {
    CRUST(
        id = "crust",
        persianName = "پوسته زمین",
        englishName = "Crust",
        innerRadiusNorm = 0.92f,
        outerRadiusNorm = 1.00f,
    ),
    MANTLE(
        id = "mantle",
        persianName = "گوشته",
        englishName = "Mantle",
        innerRadiusNorm = 0.545f,
        outerRadiusNorm = 0.92f,
    ),
    OUTER_CORE(
        id = "outer_core",
        persianName = "هسته خارجی",
        englishName = "Outer Core",
        innerRadiusNorm = 0.24f,
        outerRadiusNorm = 0.545f,
    ),
    INNER_CORE(
        id = "inner_core",
        persianName = "هسته داخلی",
        englishName = "Inner Core",
        innerRadiusNorm = 0.0f,
        outerRadiusNorm = 0.24f,
    );

    companion object {
        fun fromId(id: String): EarthLayerId? = entries.firstOrNull { it.id == id }
    }
}

data class EarthLayerInfo(
    val id: EarthLayerId,
    val physicalState: String,
    val depthRange: String,
    val composition: String,
    val temperatureRange: String,
    val densityRange: String,
    val explanation: String,
    val educationalFact: String,
    val waveBehaviorNote: String,
    val accentColor: Color,
)

enum class WaveType(
    val id: String,
    val persianName: String,
    val shortCode: String,
    val subtitle: String,
    val accentColor: Color,
) {
    P_WAVE(
        id = "p_wave",
        persianName = "موج P (اولیه)",
        shortCode = "P",
        subtitle = "فشاری / طولی",
        accentColor = Color(0xFF27C9E8),
    ),
    S_WAVE(
        id = "s_wave",
        persianName = "موج S (ثانویه)",
        shortCode = "S",
        subtitle = "برشی / عرضی",
        accentColor = Color(0xFFFF783F),
    ),
    SURFACE_WAVE(
        id = "surface_wave",
        persianName = "امواج سطحی",
        shortCode = "L/R",
        subtitle = "لاو و رایلی",
        accentColor = Color(0xFFFFC15C),
    ),
    ALL(
        id = "all",
        persianName = "همه امواج",
        shortCode = "ALL",
        subtitle = "مقایسه هم‌زمان",
        accentColor = Color(0xFF8BE9F7),
    ),
}

enum class SeismographPhase(
    val id: String,
    val persianLabel: String,
    val shortLabel: String,
    val accentColor: Color,
    val description: String,
) {
    P_ARRIVAL(
        id = "p_arrival",
        persianLabel = "ورود موج P",
        shortLabel = "P",
        accentColor = Color(0xFF27C9E8),
        description = "نخستین تکان کوچک و سریع؛ موج فشاری که پیش از سایر امواج به ایستگاه می‌رسد.",
    ),
    S_ARRIVAL(
        id = "s_arrival",
        persianLabel = "ورود موج S",
        shortLabel = "S",
        accentColor = Color(0xFFFF783F),
        description = "موج برشی با دامنه بیشتر که پس از موج P ثبت می‌شود و تنها از جامدات عبور می‌کند.",
    ),
    SURFACE_ARRIVAL(
        id = "surface_arrival",
        persianLabel = "امواج سطحی",
        shortLabel = "Surface",
        accentColor = Color(0xFFFFC15C),
        description = "قدرتمندترین و طولانی‌ترین نوسان روی سطح زمین که بیشترین نقش را در لرزش احساس‌شده دارد.",
    ),
}

data class SeismicScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val distanceKm: Int,
    val depthKm: Int,
    val illustrativeMagnitude: Float,
    val durationSec: Float,
    val pArrivalSec: Float,
    val sArrivalSec: Float,
    val surfaceArrivalSec: Float,
    val pAmp: Float,
    val sAmp: Float,
    val surfaceAmp: Float,
    val description: String,
)

data class QuizOption(
    val id: String,
    val label: String,
    val isCorrect: Boolean,
    val feedback: String,
)

data class QuizChallenge(
    val id: String,
    val question: String,
    val options: List<QuizOption>,
)

enum class MissionId(val id: String, val code: String, val rewardPoints: Int) {
    JOURNEY_TO_CENTER("mission_01", "M-01", 120),
    TRACK_P_WAVE("mission_02", "M-02", 100),
    IMPASSABLE_BOUNDARY("mission_03", "M-03", 130),
    READ_SEISMOGRAPH("mission_04", "M-04", 120),
    DISCOVER_EPICENTER("mission_05", "M-05", 130),
}

data class MissionDefinition(
    val id: MissionId,
    val title: String,
    val objective: String,
    val instruction: String,
    val scientificHint: String,
    val targetScreenName: String,
    val verificationQuestion: String? = null,
    val verificationOptions: List<QuizOption> = emptyList(),
)

enum class KnowledgeDiagramType {
    EARTH_LAYERS,
    P_WAVE_MOTION,
    S_WAVE_MOTION,
    SURFACE_WAVE_MOTION,
    SHADOW_ZONE,
    FOCUS_EPICENTER,
    SEISMOGRAPH_READING,
}

data class KnowledgeTopic(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val keyPoints: List<String>,
    val diagramType: KnowledgeDiagramType,
    val accentColor: Color,
    val relatedMissionId: MissionId? = null,
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val accentColor: Color,
)

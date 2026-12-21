package com.example.ui.navigation

enum class SeismoDestination(
    val route: String,
    val persianTitle: String,
    val showInBottomBar: Boolean = false,
) {
    HOME(
        route = "home",
        persianTitle = "خانه",
        showInBottomBar = true,
    ),
    EARTH_EXPLORER(
        route = "earth_explorer",
        persianTitle = "ساختار زمین",
        showInBottomBar = true,
    ),
    WAVE_LAB(
        route = "wave_lab",
        persianTitle = "امواج",
        showInBottomBar = true,
    ),
    SEISMOGRAPH(
        route = "seismograph",
        persianTitle = "لرزه‌نگار",
        showInBottomBar = true,
    ),
    MISSIONS(
        route = "missions",
        persianTitle = "مأموریت‌ها",
        showInBottomBar = true,
    ),
    KNOWLEDGE(
        route = "knowledge",
        persianTitle = "دانشنامه",
        showInBottomBar = false,
    ),
    PROGRESS(
        route = "progress",
        persianTitle = "پیشرفت",
        showInBottomBar = false,
    ),
    SETTINGS(
        route = "settings",
        persianTitle = "تنظیمات",
        showInBottomBar = false,
    );

    companion object {
        val bottomBarDestinations: List<SeismoDestination> =
            entries.filter { it.showInBottomBar }

        fun fromRoute(route: String): SeismoDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}

package com.nhmp.fpm.data

/** Operational enums for the Swat Expressway (SEW) sector registry. */
object Constants {
    val beats = listOf(
        "Beat 1 (KM 02–07)",
        "Beat 2 (KM 07–12)",
        "Beat 3 (KM 12–17)",
        "Sector HQ (roving)"
    )
    val stations = listOf(
        "PS Babuzai",
        "PS Alla Dhand",
        "PS Kabal",
        "PS Charbagh",
        "PS Mingora"
    )
    val directions = listOf("NB", "SB")

    /** PPC sections per FPM.md §4. */
    val ppcSections = listOf("379", "427", "431")
    const val ppcSummary =
        "PPC 379 (theft), PPC 427 (mischief causing damage), PPC 431 (mischief by injury to public road/bridge)"
}

data class AuthSession(
    val onboarded: Boolean,
    val loggedIn: Boolean,
    val officerId: String?
)

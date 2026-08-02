package com.nhmp.fpm.ai

import com.nhmp.fpm.data.Constants
import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.data.db.KmHotspot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Prompts {

    private val fmt = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    /** AI Murasla Drafter (FPM.md §2B) — formal application to the SHO. */
    fun murasla(i: Incident, officerId: String): String = """
You are an official drafting assistant for the National Highways & Motorway Police (NHMP),
Swat Expressway (SEW) Sector, Pakistan.

Draft a formal legal "Murasla" (official application) in English, addressed to the SHO of ${i.policeStation},
requesting registration of an FIR for theft and damage to the Right-of-Way protection fence
of the Swat Expressway.

Facts to cite exactly:
- Location: KM ${i.kmSegment} (${i.direction}) Swat Expressway (SEW)
- Loss: ${i.metersLost} meters of security fence stolen/damaged
- Beat: ${i.beat}
- Date of discovery: ${fmt.format(Date(i.date))}
- Reporting officer: $officerId, Fence Protection Officer, NHMP
- Case notes: ${i.notes.ifBlank { "—" }}
- Applicable law: ${Constants.ppcSummary}

Requirements: use formal police correspondence tone; include a numbered fact list; cite each PPC
section on its own line with one-line justification; end with signature block for the reporting
officer and a request acknowledgement line for the SHO. Keep it to one page. Plain text only.
""".trim()

    /** Gemini AI Strategy Engine (FPM.md §2A) — tactical patrol deployment analysis. */
    fun strategy(
        totalMeters: Int,
        firCount: Int,
        hotspots: List<KmHotspot>,
        recent: List<Incident>
    ): String {
        val hotspotText = hotspots.take(6)
            .joinToString("\n") { "- KM ${it.km}: ${it.totalMeters} m lost across ${it.cnt} incident(s)" }
            .ifBlank { "- No incidents logged yet" }
        val recentText = recent.take(8).joinToString("\n") {
            "- KM ${it.kmSegment} ${it.direction}, ${it.metersLost} m, ${it.beat}, FIR=${if (it.firRegistered) "yes" else "no"}, ${fmt.format(Date(it.date))}"
        }.ifBlank { "- None" }
        return """
You are the Strategic Deployment advisor for NHMP Swat Expressway (SEW) fence protection.
Registry stats: total fence lost = $totalMeters m, active FIRs = $firCount.

Hotspots (by KM):
$hotspotText

Recent incidents:
$recentText

Produce a concise tactical deployment plan for the next 14 days:
1) Rank the top 3 "blind spot" zones (give KM ranges like KM 8–10).
2) For each zone, prescribe exact patrol shifts (time windows, foot vs. mobile, beat assignment 1–3).
3) One SAU (Special Action Unit) roaming loop itinerary.
4) Two prevention measures per zone (e.g., community watch at interchanges, weld-and-mark fasteners).
5) A one-line talking point for the Sector Commander briefing.
Keep it scannable with short bullet lines. Plain text only.
""".trim()
    }

    /** Optional AI polish for the official Sector Report narrative. */
    fun sectorReportNarrative(rawData: String): String = """
Rewrite the following NHMP Swat Expressway (SEW) fence-protection statistics into a crisp
4–6 line executive narrative for the Sector Commander. Formal tone, plain text, no headings beyond 'SITREP:'.

$rawData
""".trim()
}

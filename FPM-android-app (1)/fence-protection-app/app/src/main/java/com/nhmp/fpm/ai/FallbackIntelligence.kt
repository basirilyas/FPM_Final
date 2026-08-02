package com.nhmp.fpm.ai

import com.nhmp.fpm.data.Constants
import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.data.db.KmHotspot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Built-in deterministic intelligence used when no Gemini key is configured
 * (or when the device is offline). Zero data leaves the device.
 */
object FallbackIntelligence {

    private val fmt = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    /** Offline Murasla template (FPM.md §2B). */
    fun murasla(i: Incident, officerId: String): String = buildString {
        appendLine("MURASLA — NATIONAL HIGHWAYS & MOTORWAY POLICE")
        appendLine("Swat Expressway (SEW) Sector")
        appendLine()
        appendLine("To,")
        appendLine("The Station House Officer (SHO),")
        appendLine(i.policeStation)
        appendLine()
        appendLine("Subject: REQUEST FOR REGISTRATION OF FIR — THEFT & DAMAGE OF RIGHT-OF-WAY FENCE, SWAT EXPRESSWAY (SEW) AT KM ${i.kmSegment} (${i.direction})")
        appendLine()
        appendLine("Respected Sir,")
        appendLine("It is submitted that during inspection of the Right-of-Way protection fence of the Swat Expressway (SEW), the following loss of government property was discovered:")
        appendLine()
        appendLine("  1. Location: KM ${i.kmSegment} (${i.direction}), Swat Expressway (SEW)")
        appendLine("  2. Loss: ${i.metersLost} meters of security fence stolen/damaged")
        appendLine("  3. Beat Area: ${i.beat}")
        appendLine("  4. Date of Discovery: ${fmt.format(Date(i.date))}")
        if (i.notes.isNotBlank()) appendLine("  5. Case Notes: ${i.notes}")
        appendLine()
        appendLine("The offence attracts the following provisions of the Pakistan Penal Code:")
        appendLine("  • PPC 379 — Punishment for theft (theft of government fence panels).")
        appendLine("  • PPC 427 — Mischief causing damage to the amount of fifty rupees (cutting of fence).")
        appendLine("  • PPC 431 — Mischief by injury to public road, bridge, river or channel (damage to expressway RoW).")
        appendLine()
        appendLine("It is therefore requested that an FIR may kindly be registered against the unknown accused person(s), investigation initiated, and a copy of the FIR shared with this office for record.")
        appendLine()
        appendLine("Yours faithfully,")
        appendLine()
        appendLine(officerId)
        appendLine("Fence Protection Officer, NHMP — SEW Sector")
        appendLine("Dated: ${fmt.format(Date())}")
        appendLine()
        appendLine("SHO Signature/Acknowledgement: ____________________")
    }

    /** Offline heuristic deployment plan (mirrors AI Strategy Engine output shape). */
    fun deploymentPlan(totalMeters: Int, firCount: Int, hotspots: List<KmHotspot>): String = buildString {
        appendLine("STRATEGIC DEPLOYMENT PLAN — SEW (offline heuristic, next 14 days)")
        appendLine("Basis: $totalMeters m cumulative loss • $firCount active FIRs • ${hotspots.size} affected KM markers")
        appendLine()
        if (hotspots.isEmpty()) {
            appendLine("No incidents logged yet. Maintain baseline Beats 1–3 rotation (2x daily mobile + 1x night foot patrol per beat) and re-run after first log.")
            return@buildString
        }
        appendLine("PRIORITY 'BLIND SPOT' ZONES:")
        hotspots.take(3).forEachIndexed { idx, h ->
            val lo = h.km - 1
            val hi = h.km + 1
            val beat = when {
                h.km in 2..6 -> "Beat 1"
                h.km in 7..11 -> "Beat 2"
                else -> "Beat 3"
            }
            appendLine("  ${idx + 1}) KM $lo–$hi (${h.totalMeters} m lost / ${h.cnt} incident(s)) — $beat")
            appendLine("     • 22:00–04:00 foot patrol, 2 officers, ±2 KM around KM ${h.km} (staging at nearest interchange).")
            appendLine("     • 06:00–10:00 & 18:00–22:00 mobile cuts with headlights-off observation stand at KM ${h.km}.")
        }
        appendLine()
        appendLine("SAU ROAMING LOOP:")
        val chain = hotspots.take(4).joinToString(" → ") { "KM ${it.km}" }
        appendLine("  • 15-minute loop: Sector HQ → $chain → Sector HQ, both carriageways, unmarked back-to-back runs at night.")
        appendLine()
        appendLine("PREVENTION MEASURES:")
        appendLine("  • Weld-and-orange-mark fasteners at highest-loss KM markers for tamper evidence.")
        appendLine("  • Community watch briefing at nearest interchanges; reward poster for theft tips.")
        appendLine()
        appendLine("BRIEFING LINE: 'Concentrated night foot patrols on the top ${minOf(3, hotspots.size)} KM clusters cover ${"%.0f".format(hotspotCoverage(hotspots))}% of cumulative fence loss.'")
    }

    /** Official Sector Report text (FPM.md §2B: print-ready). */
    fun sectorReport(
        officerId: String,
        incidents: List<Incident>,
        hotspots: List<KmHotspot>
    ): String {
        val totalMeters = incidents.sumOf { it.metersLost }
        val firCount = incidents.count { it.firRegistered }
        val pending = incidents.size - firCount
        return buildString {
            appendLine("SECTOR REPORT — FENCE PROTECTION MODEL (FPM)")
            appendLine("National Highways & Motorway Police — Swat Expressway (SEW)")
            appendLine("Reported by: $officerId        Date: ${fmt.format(Date())}")
            appendLine("=".repeat(64))
            appendLine()
            appendLine("SITREP: Cumulative fence loss stands at $totalMeters meters across ${incidents.size} incident(s). ")
            appendLine("$firCount FIR(s) registered; $pending pending. Primary risk concentration at ${hotspots.firstOrNull()?.let { "KM ${it.km}" } ?: "—"}.")
            appendLine()
            appendLine("1) INCIDENT LEDGER")
            if (incidents.isEmpty()) appendLine("   • No incidents on record.")
            incidents.forEach { i ->
                appendLine("   • ${fmt.format(Date(i.date))} | KM ${i.kmSegment} ${i.direction} | ${i.metersLost} m | ${i.beat.substringBefore(" (")} | ${i.policeStation} | ${if (i.firRegistered) "FIR REG" else "FIR PENDING"}")
            }
            appendLine()
            appendLine("2) HOTSPOT ANALYSIS (by KM marker)")
            if (hotspots.isEmpty()) appendLine("   • No hotspots.")
            hotspots.take(6).forEach { h ->
                appendLine("   • KM ${h.km}: ${h.totalMeters} m lost • ${h.cnt} incident(s)")
            }
            appendLine()
            appendLine("3) APPLICABLE LAW")
            appendLine("   • ${Constants.ppcSummary}")
            appendLine()
            appendLine("4) REMARKS")
            appendLine("   Deployment per attached Strategic Deployment Plan. Legal action via AI-drafted")
            appendLine("   Muraslas routed to respective SHOs. Compiled automatically by FPM (on-device).")
            appendLine()
            appendLine("— End of Report —")
        }
    }

    private fun hotspotCoverage(hotspots: List<KmHotspot>): Double {
        val total = hotspots.sumOf { it.totalMeters }.toDouble()
        if (total <= 0) return 0.0
        return hotspots.take(3).sumOf { it.totalMeters } / total * 100.0
    }
}

package com.lineupboard.football.model

/**
 * Predefined, fixed formation layouts.
 *
 * Coordinates are relative (0.0..1.0):
 *   x = 0.0 left touchline, 1.0 right touchline, 0.5 = center
 *   y = 0.08 near opponent goal (attacking end), 0.92 near own goal (GK end)
 *
 * These are simple static positions — no drag physics. Slots are always
 * returned in a stable order so a saved lineup re-renders identically.
 */
object Formations {

    private data class Line(val label: String, val y: Float, val xs: List<Float>)

    private fun build(vararg lines: Line): List<FormationSlot> {
        val slots = mutableListOf<FormationSlot>()
        var index = 0
        for (line in lines) {
            line.xs.forEach { x ->
                index++
                slots += FormationSlot(
                    slotId = "s$index",
                    label = line.label,
                    line = line.label,
                    x = x,
                    y = line.y,
                    assignedPlayerId = null
                )
            }
        }
        return slots
    }

    private val GK = Line("GK", 0.90f, listOf(0.5f))

    /** Returns 11 fresh, unassigned slots for the given formation. */
    fun slotsFor(type: FormationType): List<FormationSlot> = when (type) {
        FormationType.FourFourTwo -> build(
            GK,
            Line("DEF", 0.72f, listOf(0.18f, 0.40f, 0.60f, 0.82f)),
            Line("MID", 0.50f, listOf(0.18f, 0.40f, 0.60f, 0.82f)),
            Line("FWD", 0.26f, listOf(0.38f, 0.62f))
        )
        FormationType.FourThreeThree -> build(
            GK,
            Line("DEF", 0.72f, listOf(0.18f, 0.40f, 0.60f, 0.82f)),
            Line("MID", 0.50f, listOf(0.28f, 0.50f, 0.72f)),
            Line("FWD", 0.26f, listOf(0.22f, 0.50f, 0.78f))
        )
        FormationType.ThreeFiveTwo -> build(
            GK,
            Line("DEF", 0.74f, listOf(0.30f, 0.50f, 0.70f)),
            Line("MID", 0.50f, listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f)),
            Line("FWD", 0.26f, listOf(0.38f, 0.62f))
        )
        FormationType.FiveThreeTwo -> build(
            GK,
            Line("DEF", 0.74f, listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f)),
            Line("MID", 0.50f, listOf(0.28f, 0.50f, 0.72f)),
            Line("FWD", 0.26f, listOf(0.38f, 0.62f))
        )
        FormationType.FourTwoThreeOne -> build(
            GK,
            Line("DEF", 0.75f, listOf(0.18f, 0.40f, 0.60f, 0.82f)),
            Line("DM", 0.57f, listOf(0.38f, 0.62f)),
            Line("AM", 0.37f, listOf(0.24f, 0.50f, 0.76f)),
            Line("FWD", 0.18f, listOf(0.50f))
        )
        FormationType.FourThreeOneTwo -> build(
            GK,
            Line("DEF", 0.75f, listOf(0.18f, 0.40f, 0.60f, 0.82f)),
            Line("MID", 0.55f, listOf(0.28f, 0.50f, 0.72f)),
            Line("AM", 0.37f, listOf(0.50f)),
            Line("FWD", 0.20f, listOf(0.38f, 0.62f))
        )
    }

    /**
     * Returns slots for [type], preserving any assignments from [existing]
     * whose slotId still exists. Used when the user switches formation without
     * losing already-placed players where the slot positions line up.
     */
    fun remap(type: FormationType, existing: List<FormationSlot>): List<FormationSlot> {
        val byId = existing.associateBy { it.slotId }
        return slotsFor(type).map { fresh ->
            val prior = byId[fresh.slotId]
            if (prior?.assignedPlayerId != null) fresh.copy(assignedPlayerId = prior.assignedPlayerId)
            else fresh
        }
    }
}

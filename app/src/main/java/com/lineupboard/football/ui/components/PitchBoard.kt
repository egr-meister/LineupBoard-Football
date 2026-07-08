package com.lineupboard.football.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lineupboard.football.model.FormationSlot
import com.lineupboard.football.model.Player
import com.lineupboard.football.ui.theme.GraphiteDark
import com.lineupboard.football.ui.theme.LimeDeep
import com.lineupboard.football.ui.theme.LimeField
import com.lineupboard.football.ui.theme.MarkerLime
import com.lineupboard.football.ui.theme.PitchLineWhite

/**
 * Top-view football pitch with formation slots drawn as circular markers.
 *
 * Interaction is simple tap-to-assign (no drag). Positions come from fixed
 * relative coordinates, so the board is always readable and stable regardless
 * of how many players exist.
 */
@Composable
fun PitchBoard(
    slots: List<FormationSlot>,
    playerFor: (String?) -> Player?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    onSlotClick: (FormationSlot) -> Unit = {},
    markerSize: Int = 46
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        val boardWidth = maxWidth
        // Portrait pitch: a bit taller than wide for a natural top-view look.
        val boardHeight = boardWidth * 1.5f

        Box(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
                .background(LimeField)
        ) {
            // Pitch line markings.
            PitchLines(modifier = Modifier.fillMaxSize())

            val markerDp = markerSize.dp
            val half = markerDp / 2f

            slots.forEach { slot ->
                val x = slot.x.coerceIn(0f, 1f)
                val y = slot.y.coerceIn(0f, 1f)
                val xDp = boardWidth * x - half
                val yDp = boardHeight * y - half - 4.dp
                val player = playerFor(slot.assignedPlayerId)

                Column(
                    modifier = Modifier
                        .offset(x = xDp, y = yDp)
                        .width(markerDp + 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SlotMarker(
                        markerSize = markerDp,
                        player = player,
                        slotLabel = slot.label,
                        interactive = interactive,
                        onClick = { onSlotClick(slot) }
                    )
                    val caption = when {
                        player != null && player.name.isNotBlank() -> player.name
                        else -> slot.label
                    }
                    Text(
                        text = caption,
                        color = GraphiteDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .background(PitchLineWhite.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotMarker(
    markerSize: androidx.compose.ui.unit.Dp,
    player: Player?,
    slotLabel: String,
    interactive: Boolean,
    onClick: () -> Unit
) {
    val assigned = player != null
    val fill = if (assigned) MarkerLime else PitchLineWhite.copy(alpha = 0.15f)
    val base = Modifier
        .size(markerSize)
        .clip(CircleShape)
        .background(fill)
        .border(
            BorderStroke(2.dp, if (assigned) GraphiteDark else PitchLineWhite),
            CircleShape
        )
    val clickable = if (interactive) base.clickable(onClick = onClick) else base

    Box(modifier = clickable, contentAlignment = Alignment.Center) {
        val label = when {
            assigned && player?.number != null -> player.number.toString()
            assigned -> initials(player?.name)
            else -> "+"
        }
        Text(
            text = label,
            color = if (assigned) GraphiteDark else PitchLineWhite,
            fontWeight = FontWeight.Bold,
            fontSize = if (assigned) 15.sp else 18.sp
        )
    }
}

private fun initials(name: String?): String {
    if (name.isNullOrBlank()) return "?"
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

@Composable
private fun PitchLines(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val line = PitchLineWhite.copy(alpha = 0.85f)
        val stroke = Stroke(width = 3f)
        val inset = w * 0.05f

        // Alternating mow stripes for a pitch feel.
        val stripes = 8
        val stripeH = h / stripes
        for (i in 0 until stripes) {
            if (i % 2 == 0) {
                drawRect(
                    color = LimeDeep.copy(alpha = 0.20f),
                    topLeft = Offset(0f, i * stripeH),
                    size = Size(w, stripeH)
                )
            }
        }

        // Outer boundary.
        drawRect(
            color = line,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            style = stroke
        )
        // Halfway line.
        drawLine(
            color = line,
            start = Offset(inset, h / 2),
            end = Offset(w - inset, h / 2),
            strokeWidth = 3f
        )
        // Center circle + spot.
        val cr = w * 0.13f
        drawCircle(color = line, radius = cr, center = Offset(w / 2, h / 2), style = stroke)
        drawCircle(color = line, radius = 4f, center = Offset(w / 2, h / 2))

        // Penalty boxes (top = opponent goal, bottom = own goal).
        val boxW = w * 0.44f
        val boxH = h * 0.12f
        val boxLeft = (w - boxW) / 2
        // top
        drawRect(
            color = line,
            topLeft = Offset(boxLeft, inset),
            size = Size(boxW, boxH),
            style = stroke
        )
        // bottom
        drawRect(
            color = line,
            topLeft = Offset(boxLeft, h - inset - boxH),
            size = Size(boxW, boxH),
            style = stroke
        )
        // Goal areas (smaller).
        val gW = w * 0.22f
        val gH = h * 0.05f
        val gLeft = (w - gW) / 2
        drawRect(color = line, topLeft = Offset(gLeft, inset), size = Size(gW, gH), style = stroke)
        drawRect(
            color = line,
            topLeft = Offset(gLeft, h - inset - gH),
            size = Size(gW, gH),
            style = stroke
        )
    }
}

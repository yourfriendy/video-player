package com.example.ui.components

import com.example.ui.theme.AppIcons
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Ds
import com.example.ui.theme.bouncyClickable
import com.example.ui.theme.breathing
import com.example.ui.theme.flowingBorder
import com.example.ui.theme.popOnSelect
import com.example.ui.theme.shimmer
import com.example.ui.theme.staggeredEntrance

/*
 * The shared look of the two bottom sheets ("Player controls" and "Controls and more"):
 * a soft violet glow at the top, a header with a round close button, section titles with a
 * glowing icon tile, chips that fade between states, and action cards with an icon badge.
 */

/** Soft light that fades down from the top of a sheet. */
fun Modifier.sheetGlow(): Modifier = background(
    Brush.verticalGradient(
        colors = listOf(Ds.Palette.Violet.copy(alpha = 0.13f), Ds.Palette.Pink.copy(alpha = 0.04f), Color.Transparent),
        endY = 900f
    )
)

@Composable
fun SheetHeader(title: String, subtitle: String?, onClose: () -> Unit, closeTag: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Color.White, fontSize = Ds.Type.Headline, fontWeight = FontWeight.ExtraBold)
            if (subtitle != null) {
                Text(subtitle, color = Ds.Palette.Muted, fontSize = Ds.Type.Small, lineHeight = 16.sp)
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x1FFFFFFF))
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color(0x0FFFFFFF))), CircleShape)
                .bouncyClickable(pressedScale = 0.88f, onClick = onClose)
                .testTag(closeTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(AppIcons.Close, contentDescription = "Close", tint = Ds.Palette.SoftText, modifier = Modifier.size(20.dp))
        }
    }
}

/** Section title: a tinted icon tile, the name, and a hairline that fades out to the right. */
@Composable
fun SheetSection(icon: ImageVector, title: String, tint: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.34f), tint.copy(alpha = 0.10f))))
                .border(1.dp, tint.copy(alpha = 0.40f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        }
        Text(title, color = Color.White, fontSize = Ds.Type.BodyLarge, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(tint.copy(alpha = 0.35f), Color.Transparent)))
        )
    }
}

/** A choice (speed, fit, sort). The chosen one fills with a gradient of [tint]; changes fade smoothly. */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    corner: Int = 12,
    hPad: Int = 12
) {
    val shape = RoundedCornerShape(corner.dp)
    val border by animateColorAsState(if (selected) tint.copy(alpha = 0.95f) else Color(0x24FFFFFF), tween(220), label = "chip_border")
    val text by animateColorAsState(if (selected) Color.White else Ds.Palette.SoftText.copy(alpha = 0.78f), tween(220), label = "chip_text")
    val fillStart by animateColorAsState(if (selected) tint.copy(alpha = 0.80f) else Color(0x14FFFFFF), tween(220), label = "chip_fill_a")
    val fillEnd by animateColorAsState(if (selected) tint.copy(alpha = 0.45f) else Color(0x0AFFFFFF), tween(220), label = "chip_fill_b")
    Box(
        modifier = modifier
            .popOnSelect(selected)
            .then(if (selected) Modifier.shadow(5.dp, shape, ambientColor = tint.copy(alpha = 0.5f), spotColor = tint.copy(alpha = 0.5f)) else Modifier)
            .clip(shape)
            .background(Brush.linearGradient(listOf(fillStart, fillEnd)))
            .border(BorderStroke(1.dp, border), shape)
            .bouncyClickable(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = hPad.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = text,
            fontSize = Ds.Type.Label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * A full-width action: round icon badge, title, small subtitle and a chevron.
 * [hero] makes it the big highlighted one; [tint] colours the badge, border and glow.
 */
@Composable
fun SheetActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hero: Boolean = false,
    entranceIndex: Int = 0,
    titleColor: Color = Color.White,
    subtitleColor: Color = Ds.Palette.Muted
) {
    val shape = RoundedCornerShape(if (hero) Ds.Radius.Xxl else Ds.Radius.Xl)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .staggeredEntrance(entranceIndex)
            .then(if (hero) Modifier.breathing(0.008f, 3600).shadow(10.dp, shape, ambientColor = tint.copy(alpha = 0.5f), spotColor = tint.copy(alpha = 0.5f)) else Modifier)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    if (hero) listOf(tint.copy(alpha = 0.30f), Ds.Palette.Pink.copy(alpha = 0.10f))
                    else listOf(tint.copy(alpha = 0.16f), tint.copy(alpha = 0.04f))
                )
            )
            .then(
                if (hero) Modifier.flowingBorder(shape, Ds.Gradients.Sunset + Ds.Palette.Sky, 1.5.dp)
                else Modifier.border(1.dp, Brush.linearGradient(listOf(tint.copy(alpha = 0.45f), tint.copy(alpha = 0.12f))), shape)
            )
            .bouncyClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (hero) 18.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (hero) 52.dp else 42.dp)
                .clip(CircleShape)
                .then(if (hero) Modifier.shimmer(strength = 0.14f) else Modifier)
                .background(
                    if (hero) Brush.linearGradient(listOf(Ds.Palette.Violet, Ds.Palette.Pink))
                    else Brush.linearGradient(listOf(tint.copy(alpha = 0.34f), tint.copy(alpha = 0.14f)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (hero) Color.White else tint, modifier = Modifier.size(if (hero) 26.dp else 22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                color = titleColor,
                fontSize = if (hero) Ds.Type.BodyLarge else Ds.Type.Body,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(subtitle, color = subtitleColor, fontSize = Ds.Type.Small, lineHeight = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = tint.copy(alpha = 0.75f), modifier = Modifier.size(22.dp))
    }
}

/** Space between sections. */
@Composable
fun SheetGap(dp: Int = 22) = Spacer(Modifier.height(dp.dp))

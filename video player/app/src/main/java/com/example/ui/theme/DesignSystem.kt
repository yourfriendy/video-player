package com.example.ui.theme

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import android.app.ActivityManager
import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The one place that defines the app's look. Screens take colours, text sizes and corner radii from here, so a
 * change here changes the whole app and nothing drifts. [DesignTokensLintTest] fails the build if a screen uses a
 * text size or corner radius that is not on these scales.
 *
 * The Instagram-style profile viewer keeps its own near-black `Ig*` colours on purpose: people expect it to look
 * like Instagram. Everything else uses [Palette].
 */
object Ds {

    object Palette {
        // The signature sunset gradient
        val Orange = Color(0xFFF59E0B)
        val Pink = Color(0xFFEC4899)
        val Violet = Color(0xFF8B5CF6)

        // Accents and text on dark surfaces
        val Cyan = Color(0xFF5EEAD4)
        val VioletSoft = Color(0xFFA78BFA)
        val PinkSoft = Color(0xFFF472B6)
        val Muted = Color(0xFF94A3B8)
        val SoftText = Color(0xFFE2E8F0)

        // Meaning
        val Good = Color(0xFF34D399)
        val Warn = Color(0xFFFBBF24)
        val Bad = Color(0xFFFB7185)

        // The wider palette: cool tones for calm screens, warm tones for highlights
        val Sky = Color(0xFF38BDF8)
        val Indigo = Color(0xFF6366F1)
        val Teal = Color(0xFF2DD4BF)
        val Mint = Color(0xFF6EE7B7)
        val Magenta = Color(0xFFD946EF)
        val Coral = Color(0xFFFF7A59)
        val Gold = Color(0xFFFCD34D)
        val Lilac = Color(0xFFC4B5FD)
    }

    /** Ready-made colour journeys (left to right). Use with Brush.linearGradient(Ds.Gradients.Aurora). */
    object Gradients {
        val Sunset = listOf(Palette.Orange, Palette.Pink, Palette.Violet)
        val Aurora = listOf(Palette.Teal, Palette.Sky, Palette.Indigo)
        val Ocean = listOf(Palette.Sky, Palette.Indigo, Palette.Violet)
        val Candy = listOf(Palette.Magenta, Palette.Pink, Palette.Coral)
        val Meadow = listOf(Palette.Mint, Palette.Teal, Palette.Sky)
        val Ember = listOf(Palette.Gold, Palette.Orange, Palette.Coral)
    }

    /** Text sizes. Nothing smaller than 11 sp. */
    object Type {
        val Caption = 11.sp
        val Small = 12.sp
        val Label = 13.sp
        val Body = 14.sp
        val BodyLarge = 16.sp
        val Title = 18.sp
        val TitleLarge = 20.sp
        val Headline = 24.sp
        val Display = 28.sp
        val Hero = 34.sp
    }

    /** Corner radii (a circle or full pill is always allowed). */
    object Radius {
        val Xs = 4.dp
        val Sm = 8.dp
        val Md = 12.dp
        val Lg = 16.dp
        val Xl = 20.dp
        val Xxl = 24.dp
        val Sheet = 28.dp
    }

    /** The same scales as plain numbers, used by the lint test. */
    val FontScaleSp = listOf(11f, 12f, 13f, 14f, 16f, 18f, 20f, 24f, 28f, 34f)
    val RadiusScaleDp = listOf(4, 8, 12, 16, 20, 24, 28)

    /** Smallest comfortable tap target. */
    val MinTouch = 44.dp

    /** On tablets and foldables, content columns stop growing here and are centred. */
    val MaxContentWidth = 640.dp
}

/**
 * False when the person has switched animations off (system "Remove animations" / animation scale 0) or the phone
 * is a low-memory model. Decorative motion (aurora background, shimmer, spinning rings, bouncing dots) should draw
 * a still version instead.
 */
fun motionEnabled(context: Context): Boolean {
    val scale = try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    } catch (e: Exception) {
        1f
    }
    val lowRam = (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
    return scale > 0f && !lowRam
}

@Composable
fun rememberMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember { motionEnabled(context) }
}


/**
 * The person's appearance choices. [amoled] swaps the app's deep navy base for pure black, which saves battery on
 * OLED screens. It is snapshot state, so every screen that draws the base colour updates the moment it changes.
 * (A light theme is a separate, larger job: the screens still hold hundreds of colours that would have to become
 * semantic roles first. See docs/UX-FIX-PLAN.md.)
 */
object Appearance {
    private const val PREFS = "offscroll_prefs"
    private const val KEY_AMOLED = "appearance_amoled"

    var amoled by androidx.compose.runtime.mutableStateOf(false)
        private set

    fun load(context: Context) {
        amoled = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AMOLED, false)
    }

    fun setAmoled(context: Context, on: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_AMOLED, on).apply()
        amoled = on
    }
}

package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * The app's own icon set ("soft line"): 24 x 24, round 1.8 strokes, and a gentle see-through
 * fill behind the main shape, so every icon looks like a glass badge in whatever colour it is tinted.
 * Use as `AppIcons.PlayArrow`; it is a normal [ImageVector], so `Icon(AppIcons.Close, ...)` works.
 * (Generated from the design sheet; each icon is a few path strings.)
 */
object AppIcons {
    private const val SOFT = 0.26f
    private const val LINE = 1.8f

    private fun build(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .apply(block).build()

    private fun nodes(d: String) = PathParser().parsePathString(d).toNodes()
    private val ink = SolidColor(Color.Black)

    /** Soft fill + line (the main shape). */
    private fun ImageVector.Builder.fs(d: String) = addPath(
        nodes(d), fill = ink, fillAlpha = SOFT, stroke = ink, strokeLineWidth = LINE,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
    )

    /** Line only. */
    private fun ImageVector.Builder.s(d: String) = addPath(
        nodes(d), stroke = ink, strokeLineWidth = LINE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
    )

    /** Solid, no outline (dots). */
    private fun ImageVector.Builder.d(d: String) = addPath(nodes(d), fill = ink)

    /** Solid with rounded corners. */
    private fun ImageVector.Builder.ds(d: String) = addPath(
        nodes(d), fill = ink, stroke = ink, strokeLineWidth = LINE, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
    )

    /** Soft fill, no outline. */
    private fun ImageVector.Builder.f(d: String) = addPath(nodes(d), fill = ink, fillAlpha = SOFT)

    val Undo: ImageVector by lazy {
        build("AppIcons.Undo") {
        s("M9 14L4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 0 11H11")
        }
    }

    val ArrowBack: ImageVector by lazy {
        build("AppIcons.ArrowBack") {
        s("M19 12H5 M11 6l-6 6 6 6")
        }
    }

    val ArrowForward: ImageVector by lazy {
        build("AppIcons.ArrowForward") {
        s("M5 12h14 M13 6l6 6-6 6")
        }
    }

    val AccountBox: ImageVector by lazy {
        build("AppIcons.AccountBox") {
        fs("M8 3h8a5 5 0 0 1 5 5v8a5 5 0 0 1 -5 5h-8a5 5 0 0 1 -5 -5v-8a5 5 0 0 1 5 -5z")
        s("M9.4 10a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z")
        s("M7 18c.7-2.2 2.7-3.3 5-3.3s4.3 1.1 5 3.3")
        }
    }

    val Add: ImageVector by lazy {
        build("AppIcons.Add") {
        s("M12 5v14 M5 12h14")
        }
    }

    val AspectRatio: ImageVector by lazy {
        build("AppIcons.AspectRatio") {
        fs("M6 6h12a3 3 0 0 1 3 3v6a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3v-6a3 3 0 0 1 3 -3z")
        s("M7 13v-3h3 M17 11v3h-3")
        }
    }

    val AutoAwesome: ImageVector by lazy {
        build("AppIcons.AutoAwesome") {
        fs("M10 4l1.8 4.7 4.7 1.8-4.7 1.8L10 17l-1.8-4.7-4.7-1.8 4.7-1.8z")
        ds("M18 14.5l.8 1.9 1.9.8-1.9.8-.8 1.9-.8-1.9-1.9-.8 1.9-.8z")
        }
    }

    val BatteryChargingFull: ImageVector by lazy {
        build("AppIcons.BatteryChargingFull") {
        fs("M6 7h10a3 3 0 0 1 3 3v4a3 3 0 0 1 -3 3h-10a3 3 0 0 1 -3 -3v-4a3 3 0 0 1 3 -3z")
        s("M21 10.5v3")
        d("M11.5 8.5L9 12.5h3l-.5 3 3-4.2h-3z")
        }
    }

    val Bedtime: ImageVector by lazy {
        build("AppIcons.Bedtime") {
        fs("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")
        d("M15.85 6.5a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0z")
        }
    }

    val Bolt: ImageVector by lazy {
        build("AppIcons.Bolt") {
        fs("M13 3L5 13.5h6l-1 7.5 8-10.5h-6z")
        }
    }

    val BrightnessHigh: ImageVector by lazy {
        build("AppIcons.BrightnessHigh") {
        fs("M8.2 12a3.8 3.8 0 1 0 7.6 0a3.8 3.8 0 1 0 -7.6 0z")
        s("M12 2.8v2.2 M12 19v2.2 M2.8 12H5 M19 12h2.2 M5.5 5.5l1.5 1.5 M17 17l1.5 1.5 M18.5 5.5L17 7 M7 17l-1.5 1.5")
        }
    }

    val BrightnessLow: ImageVector by lazy {
        build("AppIcons.BrightnessLow") {
        fs("M8.8 12a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0 -6.4 0z")
        s("M12 4.5v1.5 M12 18v1.5 M4.5 12H6 M18 12h1.5")
        }
    }

    val BugReport: ImageVector by lazy {
        build("AppIcons.BugReport") {
        fs("M12 8h0a4 4 0 0 1 4 4v3a4 4 0 0 1 -4 4h0a4 4 0 0 1 -4 -4v-3a4 4 0 0 1 4 -4z")
        s("M10 8a2 2 0 0 1 4 0 M4 11h4 M16 11h4 M4 17h4 M16 17h4 M12 12v7 M9 5l1.5 1.5 M15 5l-1.5 1.5")
        }
    }

    val CalendarMonth: ImageVector by lazy {
        build("AppIcons.CalendarMonth") {
        fs("M7 5h10a4 4 0 0 1 4 4v8a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4v-8a4 4 0 0 1 4 -4z")
        s("M3 10h18 M8 3v4 M16 3v4")
        d("M7.1 14a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")
        d("M11.1 14a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")
        d("M15.1 14a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")
        d("M7.1 17.5a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")
        d("M11.1 17.5a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")
        }
    }

    val Check: ImageVector by lazy {
        build("AppIcons.Check") {
        s("M5 12.5l4.5 4.5L19 7.5")
        }
    }

    val CheckCircle: ImageVector by lazy {
        build("AppIcons.CheckCircle") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M8 12.3l2.8 2.8 5-5.6")
        }
    }

    val ChevronRight: ImageVector by lazy {
        build("AppIcons.ChevronRight") {
        s("M9 5l7 7-7 7")
        }
    }

    val Close: ImageVector by lazy {
        build("AppIcons.Close") {
        s("M6 6l12 12 M18 6L6 18")
        }
    }

    val Code: ImageVector by lazy {
        build("AppIcons.Code") {
        s("M8 7l-5 5 5 5 M16 7l5 5-5 5 M13.5 5l-3 14")
        }
    }

    val Collections: ImageVector by lazy {
        build("AppIcons.Collections") {
        fs("M9 6h9a3 3 0 0 1 3 3v9a3 3 0 0 1 -3 3h-9a3 3 0 0 1 -3 -3v-9a3 3 0 0 1 3 -3z")
        s("M3 17V7a4 4 0 0 1 4-4h10 M8 18l3.5-3.8 2.5 2.6 2-2 2.5 3.2")
        d("M9.9 10.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")
        }
    }

    val ContentCopy: ImageVector by lazy {
        build("AppIcons.ContentCopy") {
        fs("M12 9h6a3 3 0 0 1 3 3v6a3 3 0 0 1 -3 3h-6a3 3 0 0 1 -3 -3v-6a3 3 0 0 1 3 -3z")
        s("M15 9V7a3 3 0 0 0-3-3H7a3 3 0 0 0-3 3v5a3 3 0 0 0 3 3h2")
        }
    }

    val ContentPaste: ImageVector by lazy {
        build("AppIcons.ContentPaste") {
        fs("M8 5h8a4 4 0 0 1 4 4v8a4 4 0 0 1 -4 4h-8a4 4 0 0 1 -4 -4v-8a4 4 0 0 1 4 -4z")
        fs("M10.0 3h4.0a1.5 1.5 0 0 1 1.5 1.5v1.0a1.5 1.5 0 0 1 -1.5 1.5h-4.0a1.5 1.5 0 0 1 -1.5 -1.5v-1.0a1.5 1.5 0 0 1 1.5 -1.5z")
        s("M8.5 12h7 M8.5 16h4.5")
        }
    }

    val DarkMode: ImageVector by lazy {
        build("AppIcons.DarkMode") {
        fs("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")
        ds("M17 5.5l.6 1.4 1.4.6-1.4.6-.6 1.4-.6-1.4-1.4-.6 1.4-.6z")
        }
    }

    val DataUsage: ImageVector by lazy {
        build("AppIcons.DataUsage") {
        s("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        f("M12 3a9 9 0 0 1 9 9h-9z")
        s("M12 3v9h9")
        }
    }

    val Delete: ImageVector by lazy {
        build("AppIcons.Delete") {
        fs("M6 8h12l-1 12a2 2 0 0 1-2 1.8H9a2 2 0 0 1-2-1.8z")
        s("M4 8h16 M9 8V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V8 M10 12v5 M14 12v5")
        }
    }

    val DeleteForever: ImageVector by lazy {
        build("AppIcons.DeleteForever") {
        fs("M6 8h12l-1 12a2 2 0 0 1-2 1.8H9a2 2 0 0 1-2-1.8z")
        s("M4 8h16 M9 8V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V8 M10 12.5l4 4 M14 12.5l-4 4")
        }
    }

    val Download: ImageVector by lazy {
        build("AppIcons.Download") {
        f("M4 17h16v1.5a2.5 2.5 0 0 1-2.5 2.5h-11A2.5 2.5 0 0 1 4 18.5z")
        s("M12 4v11 M7.5 10.5l4.5 4.5 4.5-4.5 M4 17v1.5A2.5 2.5 0 0 0 6.5 21h11a2.5 2.5 0 0 0 2.5-2.5V17")
        }
    }

    val EmojiEmotions: ImageVector by lazy {
        build("AppIcons.EmojiEmotions") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        d("M7.9 10a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")
        d("M13.9 10a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")
        s("M8.5 14.5c.9 1.6 2.1 2.3 3.5 2.3s2.6-.7 3.5-2.3")
        }
    }

    val ErrorOutline: ImageVector by lazy {
        build("AppIcons.ErrorOutline") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M12 7.5v5.5")
        d("M10.85 16.6a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0z")
        }
    }

    val ExpandMore: ImageVector by lazy {
        build("AppIcons.ExpandMore") {
        s("M6 9l6 6 6-6")
        }
    }

    val Extension: ImageVector by lazy {
        build("AppIcons.Extension") {
        fs("M10 6V4.5a2 2 0 0 1 4 0V6h4a1.5 1.5 0 0 1 1.5 1.5V11h-1.5a2 2 0 0 0 0 4h1.5v3.5A1.5 1.5 0 0 1 18 20H5.5A1.5 1.5 0 0 1 4 18.5V15h1.5a2 2 0 0 0 0-4H4V7.5A1.5 1.5 0 0 1 5.5 6z")
        }
    }

    val FastForward: ImageVector by lazy {
        build("AppIcons.FastForward") {
        fs("M4 6.5v11l8-5.5z")
        fs("M12.5 6.5v11l8-5.5z")
        }
    }

    val FastRewind: ImageVector by lazy {
        build("AppIcons.FastRewind") {
        fs("M20 6.5v11l-8-5.5z")
        fs("M11.5 6.5v11l-8-5.5z")
        }
    }

    val Favorite: ImageVector by lazy {
        build("AppIcons.Favorite") {
        ds("M12 20.5s-8.5-5-8.5-11A4.5 4.5 0 0 1 12 7a4.5 4.5 0 0 1 8.5 2.5c0 6-8.5 11-8.5 11z")
        }
    }

    val FavoriteBorder: ImageVector by lazy {
        build("AppIcons.FavoriteBorder") {
        s("M12 20.5s-8.5-5-8.5-11A4.5 4.5 0 0 1 12 7a4.5 4.5 0 0 1 8.5 2.5c0 6-8.5 11-8.5 11z")
        }
    }

    val Folder: ImageVector by lazy {
        build("AppIcons.Folder") {
        fs("M3 7.5A2.5 2.5 0 0 1 5.5 5H9l2 2.5h7.5A2.5 2.5 0 0 1 21 10v7.5a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5z")
        s("M3 11h18")
        }
    }

    val Forward10: ImageVector by lazy {
        build("AppIcons.Forward10") {
        s("M12 4.5l3.5 2.5-3.5 2.5 M12 7a7 7 0 1 0 7 7 M9.8 12.8l1.4-.9v4.6")
        s("M14.6 11.9h0.0a1.6 1.6 0 0 1 1.6 1.6v1.3999999999999995a1.6 1.6 0 0 1 -1.6 1.6h-0.0a1.6 1.6 0 0 1 -1.6 -1.6v-1.3999999999999995a1.6 1.6 0 0 1 1.6 -1.6z")
        }
    }

    val Replay10: ImageVector by lazy {
        build("AppIcons.Replay10") {
        s("M12 4.5L8.5 7l3.5 2.5 M12 7a7 7 0 1 1-7 7 M9.8 12.8l1.4-.9v4.6")
        s("M14.6 11.9h0.0a1.6 1.6 0 0 1 1.6 1.6v1.3999999999999995a1.6 1.6 0 0 1 -1.6 1.6h-0.0a1.6 1.6 0 0 1 -1.6 -1.6v-1.3999999999999995a1.6 1.6 0 0 1 1.6 -1.6z")
        }
    }

    val Gesture: ImageVector by lazy {
        build("AppIcons.Gesture") {
        s("M4 16c3-9 5-9 6-4s3 6 5 2 3-6 5-3")
        d("M2.8 16a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
        }
    }

    val GridOn: ImageVector by lazy {
        build("AppIcons.GridOn") {
        fs("M7 3h10a4 4 0 0 1 4 4v10a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4v-10a4 4 0 0 1 4 -4z")
        s("M9 3v18 M15 3v18 M3 9h18 M3 15h18")
        }
    }

    val GridView: ImageVector by lazy {
        build("AppIcons.GridView") {
        fs("M5.7 3.5h2.5999999999999996a2.2 2.2 0 0 1 2.2 2.2v2.5999999999999996a2.2 2.2 0 0 1 -2.2 2.2h-2.5999999999999996a2.2 2.2 0 0 1 -2.2 -2.2v-2.5999999999999996a2.2 2.2 0 0 1 2.2 -2.2z")
        fs("M15.7 3.5h2.5999999999999996a2.2 2.2 0 0 1 2.2 2.2v2.5999999999999996a2.2 2.2 0 0 1 -2.2 2.2h-2.5999999999999996a2.2 2.2 0 0 1 -2.2 -2.2v-2.5999999999999996a2.2 2.2 0 0 1 2.2 -2.2z")
        fs("M5.7 13.5h2.5999999999999996a2.2 2.2 0 0 1 2.2 2.2v2.5999999999999996a2.2 2.2 0 0 1 -2.2 2.2h-2.5999999999999996a2.2 2.2 0 0 1 -2.2 -2.2v-2.5999999999999996a2.2 2.2 0 0 1 2.2 -2.2z")
        fs("M15.7 13.5h2.5999999999999996a2.2 2.2 0 0 1 2.2 2.2v2.5999999999999996a2.2 2.2 0 0 1 -2.2 2.2h-2.5999999999999996a2.2 2.2 0 0 1 -2.2 -2.2v-2.5999999999999996a2.2 2.2 0 0 1 2.2 -2.2z")
        }
    }

    val Group: ImageVector by lazy {
        build("AppIcons.Group") {
        fs("M6 9a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")
        fs("M14.6 10a2.4 2.4 0 1 0 4.8 0a2.4 2.4 0 1 0 -4.8 0z")
        s("M3.5 19c.5-3 2.7-4.5 5.5-4.5s5 1.5 5.5 4.5 M15.5 14.8c2.4-.3 4.5.9 5 4")
        }
    }

    val Hd: ImageVector by lazy {
        build("AppIcons.Hd") {
        fs("M7 5h10a4 4 0 0 1 4 4v6a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4v-6a4 4 0 0 1 4 -4z")
        s("M7.5 9.5v5 M7.5 12h4 M11.5 9.5v5 M14.8 9.5v5h1.2a2.5 2.5 0 0 0 2.5-2.5 2.5 2.5 0 0 0-2.5-2.5z")
        }
    }

    val History: ImageVector by lazy {
        build("AppIcons.History") {
        f("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z")
        s("M4 12a8 8 0 1 0 2.5-5.8L4 8.5 M4 4v4.5h4.5 M12 8v4.2l2.8 1.8")
        }
    }

    val Info: ImageVector by lazy {
        build("AppIcons.Info") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M12 11v5.5")
        d("M10.85 7.8a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0z")
        }
    }

    val KeyboardArrowDown: ImageVector by lazy {
        build("AppIcons.KeyboardArrowDown") {
        s("M7 10l5 5 5-5")
        }
    }

    val Language: ImageVector by lazy {
        build("AppIcons.Language") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M3 12h18 M12 3c2.8 2.6 4 5.6 4 9s-1.2 6.4-4 9c-2.8-2.6-4-5.6-4-9s1.2-6.4 4-9")
        }
    }

    val LightMode: ImageVector by lazy {
        build("AppIcons.LightMode") {
        fs("M7.8 12a4.2 4.2 0 1 0 8.4 0a4.2 4.2 0 1 0 -8.4 0z")
        s("M12 2.8v2.2 M12 19v2.2 M2.8 12H5 M19 12h2.2 M5.5 5.5l1.5 1.5 M17 17l1.5 1.5 M18.5 5.5L17 7 M7 17l-1.5 1.5")
        }
    }

    val Link: ImageVector by lazy {
        build("AppIcons.Link") {
        s("M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1 M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1")
        }
    }

    val Lock: ImageVector by lazy {
        build("AppIcons.Lock") {
        fs("M8.0 10.5h8.0a3.5 3.5 0 0 1 3.5 3.5v3.5a3.5 3.5 0 0 1 -3.5 3.5h-8.0a3.5 3.5 0 0 1 -3.5 -3.5v-3.5a3.5 3.5 0 0 1 3.5 -3.5z")
        s("M8 10.5V8a4 4 0 0 1 8 0v2.5 M12 16v1.8")
        d("M10.8 15.3a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
        }
    }

    val LockOpen: ImageVector by lazy {
        build("AppIcons.LockOpen") {
        fs("M8.0 10.5h8.0a3.5 3.5 0 0 1 3.5 3.5v3.5a3.5 3.5 0 0 1 -3.5 3.5h-8.0a3.5 3.5 0 0 1 -3.5 -3.5v-3.5a3.5 3.5 0 0 1 3.5 -3.5z")
        s("M8 10.5V8a4 4 0 0 1 7.6-1.7 M12 16v1.8")
        d("M10.8 15.3a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
        }
    }

    val Loop: ImageVector by lazy {
        build("AppIcons.Loop") {
        s("M4 11V9.5A3.5 3.5 0 0 1 7.5 6H18 M15 3l3 3-3 3")
        s("M20 13v1.5a3.5 3.5 0 0 1-3.5 3.5H6 M9 21l-3-3 3-3")
        }
    }

    val Repeat: ImageVector by lazy {
        build("AppIcons.Repeat") {
        s("M4 11V9.5A3.5 3.5 0 0 1 7.5 6H18 M15 3l3 3-3 3")
        s("M20 13v1.5a3.5 3.5 0 0 1-3.5 3.5H6 M9 21l-3-3 3-3")
        }
    }

    val RepeatOne: ImageVector by lazy {
        build("AppIcons.RepeatOne") {
        s("M4 11V9.5A3.5 3.5 0 0 1 7.5 6H18 M15 3l3 3-3 3")
        s("M20 13v1.5a3.5 3.5 0 0 1-3.5 3.5H6 M9 21l-3-3 3-3")
        s("M11 10.8l1.4-1v5.4")
        }
    }

    val MoreHoriz: ImageVector by lazy {
        build("AppIcons.MoreHoriz") {
        d("M3.8 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        d("M10.3 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        d("M16.8 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        }
    }

    val MoreVert: ImageVector by lazy {
        build("AppIcons.MoreVert") {
        d("M10.3 5.5a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        d("M10.3 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        d("M10.3 18.5a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        }
    }

    val Movie: ImageVector by lazy {
        build("AppIcons.Movie") {
        fs("M6.5 5h11.0a3.5 3.5 0 0 1 3.5 3.5v7.0a3.5 3.5 0 0 1 -3.5 3.5h-11.0a3.5 3.5 0 0 1 -3.5 -3.5v-7.0a3.5 3.5 0 0 1 3.5 -3.5z")
        s("M7.5 5v14 M16.5 5v14 M3 9.5h4.5 M3 14.5h4.5 M16.5 9.5H21 M16.5 14.5H21")
        }
    }

    val MusicNote: ImageVector by lazy {
        build("AppIcons.MusicNote") {
        s("M9 18V6l10-2v12")
        fs("M3.9 18a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z")
        fs("M13.9 16a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z")
        }
    }

    val NewReleases: ImageVector by lazy {
        build("AppIcons.NewReleases") {
        fs("M12 2.8l2.5 1.8 3.1-.2 1 2.9 2.4 2-1 2.9 1 2.9-2.4 2-1 2.9-3.1-.2-2.5 1.8-2.5-1.8-3.1.2-1-2.9-2.4-2 1-2.9-1-2.9 2.4-2 1-2.9 3.1.2z")
        s("M12 8v5")
        d("M10.9 16a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")
        }
    }

    val Verified: ImageVector by lazy {
        build("AppIcons.Verified") {
        fs("M12 2.8l2.5 1.8 3.1-.2 1 2.9 2.4 2-1 2.9 1 2.9-2.4 2-1 2.9-3.1-.2-2.5 1.8-2.5-1.8-3.1.2-1-2.9-2.4-2 1-2.9-1-2.9 2.4-2 1-2.9 3.1.2z")
        s("M8.5 12.2l2.4 2.4 4.6-4.8")
        }
    }

    val Notifications: ImageVector by lazy {
        build("AppIcons.Notifications") {
        fs("M6 17v-6a6 6 0 0 1 12 0v6l1.5 2h-15z")
        s("M10 21a2.2 2.2 0 0 0 4 0 M12 3v2")
        }
    }

    val NotificationsOff: ImageVector by lazy {
        build("AppIcons.NotificationsOff") {
        fs("M6 17v-6a6 6 0 0 1 12 0v6l1.5 2h-15z")
        s("M10 21a2.2 2.2 0 0 0 4 0 M12 3v2 M4 4l16 16")
        }
    }

    val OpenInNew: ImageVector by lazy {
        build("AppIcons.OpenInNew") {
        s("M14 4h6v6 M20 4l-9 9 M18 14v3.5A2.5 2.5 0 0 1 15.5 20h-9A2.5 2.5 0 0 1 4 17.5v-9A2.5 2.5 0 0 1 6.5 6H10")
        }
    }

    val Pause: ImageVector by lazy {
        build("AppIcons.Pause") {
        ds("M7.6 4.5h0.7999999999999998a1.6 1.6 0 0 1 1.6 1.6v11.8a1.6 1.6 0 0 1 -1.6 1.6h-0.7999999999999998a1.6 1.6 0 0 1 -1.6 -1.6v-11.8a1.6 1.6 0 0 1 1.6 -1.6z")
        ds("M15.6 4.5h0.7999999999999998a1.6 1.6 0 0 1 1.6 1.6v11.8a1.6 1.6 0 0 1 -1.6 1.6h-0.7999999999999998a1.6 1.6 0 0 1 -1.6 -1.6v-11.8a1.6 1.6 0 0 1 1.6 -1.6z")
        }
    }

    val Person: ImageVector by lazy {
        build("AppIcons.Person") {
        fs("M8.2 8a3.8 3.8 0 1 0 7.6 0a3.8 3.8 0 1 0 -7.6 0z")
        s("M4.5 20c.9-3.8 3.9-5.6 7.5-5.6s6.6 1.8 7.5 5.6")
        }
    }

    val PictureInPictureAlt: ImageVector by lazy {
        build("AppIcons.PictureInPictureAlt") {
        fs("M6.5 5h11.0a3.5 3.5 0 0 1 3.5 3.5v7.0a3.5 3.5 0 0 1 -3.5 3.5h-11.0a3.5 3.5 0 0 1 -3.5 -3.5v-7.0a3.5 3.5 0 0 1 3.5 -3.5z")
        ds("M13.5 11.5h3.0a1.5 1.5 0 0 1 1.5 1.5v1.5a1.5 1.5 0 0 1 -1.5 1.5h-3.0a1.5 1.5 0 0 1 -1.5 -1.5v-1.5a1.5 1.5 0 0 1 1.5 -1.5z")
        }
    }

    val Place: ImageVector by lazy {
        build("AppIcons.Place") {
        fs("M12 21s-6.5-5.7-6.5-11a6.5 6.5 0 0 1 13 0c0 5.3-6.5 11-6.5 11z")
        s("M9.6 10a2.4 2.4 0 1 0 4.8 0a2.4 2.4 0 1 0 -4.8 0z")
        }
    }

    val PlayArrow: ImageVector by lazy {
        build("AppIcons.PlayArrow") {
        ds("M8 5.2v13.6a.9.9 0 0 0 1.4.8l10-6.8a.9.9 0 0 0 0-1.5L9.4 4.4A.9.9 0 0 0 8 5.2z")
        }
    }

    val PlayCircle: ImageVector by lazy {
        build("AppIcons.PlayCircle") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        ds("M10.2 8.6v6.8l5.6-3.4z")
        }
    }

    val PlaylistAdd: ImageVector by lazy {
        build("AppIcons.PlaylistAdd") {
        s("M4 7h11 M4 12h7 M4 17h7 M17.5 13v7 M14 16.5h7")
        }
    }

    val PlaylistPlay: ImageVector by lazy {
        build("AppIcons.PlaylistPlay") {
        s("M4 7h12 M4 12h7 M4 17h7")
        ds("M15 13.5v6l5-3z")
        }
    }

    val PushPin: ImageVector by lazy {
        build("AppIcons.PushPin") {
        fs("M9 4h6l-.7 5.3 3 3.2v1.5H6.7v-1.5l3-3.2z")
        s("M12 14.5V21")
        }
    }

    val QueueMusic: ImageVector by lazy {
        build("AppIcons.QueueMusic") {
        s("M4 6h12 M4 11h8 M4 16h5 M18 19V9l3-1")
        fs("M13.8 19a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0 -4.4 0z")
        }
    }

    val Refresh: ImageVector by lazy {
        build("AppIcons.Refresh") {
        s("M19.5 12a7.5 7.5 0 1 1-2.2-5.3 M19.5 4v4.5H15")
        }
    }

    val Schedule: ImageVector by lazy {
        build("AppIcons.Schedule") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M12 7.5V12l3 2")
        }
    }

    val WatchLater: ImageVector by lazy {
        build("AppIcons.WatchLater") {
        fs("M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z")
        s("M12 7.5V12l3 2")
        }
    }

    val Search: ImageVector by lazy {
        build("AppIcons.Search") {
        fs("M4.0 10.5a6.5 6.5 0 1 0 13.0 0a6.5 6.5 0 1 0 -13.0 0z")
        s("M15.5 15.5L20.5 20.5")
        }
    }

    val SearchOff: ImageVector by lazy {
        build("AppIcons.SearchOff") {
        fs("M4.0 10.5a6.5 6.5 0 1 0 13.0 0a6.5 6.5 0 1 0 -13.0 0z")
        s("M15.5 15.5L20.5 20.5 M8.2 8.2l4.6 4.6 M12.8 8.2l-4.6 4.6")
        }
    }

    val Settings: ImageVector by lazy {
        build("AppIcons.Settings") {
        fs("M12 2.8l1.6 2.4a7 7 0 0 1 2 .8l2.8-.5 1.5 2.5-1.8 2.2c.2.7.2 1.4 0 2.1l1.8 2.2-1.5 2.5-2.8-.5a7 7 0 0 1-2 .8L12 21.2l-1.6-2.4a7 7 0 0 1-2-.8l-2.8.5-1.5-2.5 1.8-2.2a7 7 0 0 1 0-2.1L4.1 7.8l1.5-2.5 2.8.5a7 7 0 0 1 2-.8z")
        s("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")
        }
    }

    val Share: ImageVector by lazy {
        build("AppIcons.Share") {
        fs("M3.2 12a2.8 2.8 0 1 0 5.6 0a2.8 2.8 0 1 0 -5.6 0z")
        fs("M15.2 6a2.8 2.8 0 1 0 5.6 0a2.8 2.8 0 1 0 -5.6 0z")
        fs("M15.2 18a2.8 2.8 0 1 0 5.6 0a2.8 2.8 0 1 0 -5.6 0z")
        s("M8.5 10.7l7-3.9 M8.5 13.3l7 3.9")
        }
    }

    val Shuffle: ImageVector by lazy {
        build("AppIcons.Shuffle") {
        s("M3 7h3.5c3 0 4 2 5.5 5s2.5 5 5.5 5H21 M3 17h3.5c1.5 0 2.6-.5 3.5-1.6 M13.5 8.6c.9-1 2-1.6 3.5-1.6H21 M18 4l3 3-3 3 M18 14l3 3-3 3")
        }
    }

    val SkipNext: ImageVector by lazy {
        build("AppIcons.SkipNext") {
        ds("M6 5.5v13l9-6.5z")
        s("M18.5 5v14")
        }
    }

    val SkipPrevious: ImageVector by lazy {
        build("AppIcons.SkipPrevious") {
        ds("M18 5.5v13l-9-6.5z")
        s("M5.5 5v14")
        }
    }

    val Sort: ImageVector by lazy {
        build("AppIcons.Sort") {
        s("M4 7h10 M4 12h7 M4 17h4 M18 6v12 M15.5 15.5L18 18l2.5-2.5")
        }
    }

    val Speed: ImageVector by lazy {
        build("AppIcons.Speed") {
        f("M4.5 17.5a8.5 8.5 0 1 1 15 0z")
        s("M4.5 17.5a8.5 8.5 0 1 1 15 0 M12 14l4-4.5")
        d("M10.6 14.2a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0 -2.8 0z")
        }
    }

    val Star: ImageVector by lazy {
        build("AppIcons.Star") {
        ds("M12 3.5l2.6 5.4 5.9.8-4.3 4.1 1 5.9L12 16.9 6.8 19.7l1-5.9-4.3-4.1 5.9-.8z")
        }
    }

    val StarBorder: ImageVector by lazy {
        build("AppIcons.StarBorder") {
        s("M12 3.5l2.6 5.4 5.9.8-4.3 4.1 1 5.9L12 16.9 6.8 19.7l1-5.9-4.3-4.1 5.9-.8z")
        }
    }

    val Storage: ImageVector by lazy {
        build("AppIcons.Storage") {
        fs("M6 4h12a3 3 0 0 1 3 3v1a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3v-1a3 3 0 0 1 3 -3z")
        fs("M6 13h12a3 3 0 0 1 3 3v1a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3v-1a3 3 0 0 1 3 -3z")
        d("M6 7.5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0z")
        d("M6 16.5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0z")
        }
    }

    val Subtitles: ImageVector by lazy {
        build("AppIcons.Subtitles") {
        fs("M7 5h10a4 4 0 0 1 4 4v6a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4v-6a4 4 0 0 1 4 -4z")
        s("M7 11.5h4 M13 11.5h4 M7 15h2 M11.5 15h5")
        }
    }

    val SubtitlesOff: ImageVector by lazy {
        build("AppIcons.SubtitlesOff") {
        fs("M7 5h10a4 4 0 0 1 4 4v6a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4v-6a4 4 0 0 1 4 -4z")
        s("M7 11.5h4 M13 11.5h4 M7 15h2 M11.5 15h5 M4 4l16 16")
        }
    }

    val SwapHoriz: ImageVector by lazy {
        build("AppIcons.SwapHoriz") {
        s("M4 8h16 M16 4l4 4-4 4 M20 16H4 M8 12l-4 4 4 4")
        }
    }

    val SwapVert: ImageVector by lazy {
        build("AppIcons.SwapVert") {
        s("M8 4v16 M4 8l4-4 4 4 M16 20V4 M12 16l4 4 4-4")
        }
    }

    val Swipe: ImageVector by lazy {
        build("AppIcons.Swipe") {
        s("M3 12h5 M5.5 9.5L3 12l2.5 2.5 M21 12h-5 M18.5 9.5L21 12l-2.5 2.5")
        fs("M8.8 12a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0 -6.4 0z")
        }
    }

    val Sync: ImageVector by lazy {
        build("AppIcons.Sync") {
        s("M4 12a8 8 0 0 1 13.5-5.8L20 8.5 M20 4v4.5h-4.5 M20 12a8 8 0 0 1-13.5 5.8L4 15.5 M4 20v-4.5h4.5")
        }
    }

    val SystemUpdate: ImageVector by lazy {
        build("AppIcons.SystemUpdate") {
        fs("M9.5 2.5h5a3 3 0 0 1 3 3v13a3 3 0 0 1 -3 3h-5a3 3 0 0 1 -3 -3v-13a3 3 0 0 1 3 -3z")
        s("M12 7v7 M9 11.5l3 3 3-3")
        }
    }

    val Tag: ImageVector by lazy {
        build("AppIcons.Tag") {
        s("M9 4L7 20 M17 4l-2 16 M4.5 9h16 M3.5 15h16")
        }
    }

    val Timer: ImageVector by lazy {
        build("AppIcons.Timer") {
        fs("M4.5 13.5a7.5 7.5 0 1 0 15.0 0a7.5 7.5 0 1 0 -15.0 0z")
        s("M9.5 2.5h5 M12 13.5l2.8-3 M18.5 6l1.5 1.5")
        }
    }

    val TouchApp: ImageVector by lazy {
        build("AppIcons.TouchApp") {
        fs("M9 11V6a1.8 1.8 0 0 1 3.6 0v5.5l3.6.9a2 2 0 0 1 1.6 2.3l-.7 4.4A2 2 0 0 1 15.2 21H11a2 2 0 0 1-1.6-.8L6 15.5a1.7 1.7 0 0 1 2.5-2.2L9 14z")
        s("M5.2 8.2A5.6 5.6 0 0 1 16.4 8.2")
        }
    }

    val Tune: ImageVector by lazy {
        build("AppIcons.Tune") {
        s("M4 7h9 M17 7h3 M4 12h3 M11 12h9 M4 17h10 M18 17h2")
        fs("M13 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")
        fs("M7 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")
        fs("M14 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")
        }
    }

    val VideoLibrary: ImageVector by lazy {
        build("AppIcons.VideoLibrary") {
        fs("M10.5 7h7.0a3.5 3.5 0 0 1 3.5 3.5v7.0a3.5 3.5 0 0 1 -3.5 3.5h-7.0a3.5 3.5 0 0 1 -3.5 -3.5v-7.0a3.5 3.5 0 0 1 3.5 -3.5z")
        s("M4 17V6.5A2.5 2.5 0 0 1 6.5 4H17")
        ds("M12.5 11.5v5l4-2.5z")
        }
    }

    val Videocam: ImageVector by lazy {
        build("AppIcons.Videocam") {
        fs("M6.5 6.5h5.5a3.5 3.5 0 0 1 3.5 3.5v4.0a3.5 3.5 0 0 1 -3.5 3.5h-5.5a3.5 3.5 0 0 1 -3.5 -3.5v-4.0a3.5 3.5 0 0 1 3.5 -3.5z")
        fs("M15.5 10.5l5-3v9l-5-3z")
        }
    }

    val VideocamOff: ImageVector by lazy {
        build("AppIcons.VideocamOff") {
        fs("M6.5 6.5h5.5a3.5 3.5 0 0 1 3.5 3.5v4.0a3.5 3.5 0 0 1 -3.5 3.5h-5.5a3.5 3.5 0 0 1 -3.5 -3.5v-4.0a3.5 3.5 0 0 1 3.5 -3.5z")
        fs("M15.5 10.5l5-3v9l-5-3z")
        s("M4 4l16 16")
        }
    }

    val ViewStream: ImageVector by lazy {
        build("AppIcons.ViewStream") {
        fs("M6.5 3.5h11.0a2.5 2.5 0 0 1 2.5 2.5v2.0a2.5 2.5 0 0 1 -2.5 2.5h-11.0a2.5 2.5 0 0 1 -2.5 -2.5v-2.0a2.5 2.5 0 0 1 2.5 -2.5z")
        fs("M6.5 13.5h11.0a2.5 2.5 0 0 1 2.5 2.5v2.0a2.5 2.5 0 0 1 -2.5 2.5h-11.0a2.5 2.5 0 0 1 -2.5 -2.5v-2.0a2.5 2.5 0 0 1 2.5 -2.5z")
        }
    }

    val Visibility: ImageVector by lazy {
        build("AppIcons.Visibility") {
        fs("M2.8 12C4.8 8 8.2 5.8 12 5.8s7.2 2.2 9.2 6.2c-2 4-5.4 6.2-9.2 6.2S4.8 16 2.8 12z")
        s("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")
        d("M10.9 12a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")
        }
    }

    val VolumeDown: ImageVector by lazy {
        build("AppIcons.VolumeDown") {
        fs("M4 10v4h3.5L12 18V6L7.5 10z")
        s("M15.5 9.5a3.5 3.5 0 0 1 0 5")
        }
    }

    val VolumeUp: ImageVector by lazy {
        build("AppIcons.VolumeUp") {
        fs("M4 10v4h3.5L12 18V6L7.5 10z")
        s("M15.5 9.5a3.5 3.5 0 0 1 0 5 M18 7a7 7 0 0 1 0 10")
        }
    }

    val VolumeMute: ImageVector by lazy {
        build("AppIcons.VolumeMute") {
        fs("M4 10v4h3.5L12 18V6L7.5 10z")
        s("M16 9.5l4 5 M20 9.5l-4 5")
        }
    }

    val VolumeOff: ImageVector by lazy {
        build("AppIcons.VolumeOff") {
        fs("M4 10v4h3.5L12 18V6L7.5 10z")
        s("M4 4l16 16")
        }
    }

    val Warning: ImageVector by lazy {
        build("AppIcons.Warning") {
        fs("M12 3.8l9 15.6a1 1 0 0 1-.9 1.5H3.9a1 1 0 0 1-.9-1.5z")
        s("M12 9.5v4.5")
        d("M10.85 17.2a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0z")
        }
    }

    val WifiOff: ImageVector by lazy {
        build("AppIcons.WifiOff") {
        s("M2.5 9a14 14 0 0 1 19 0 M5.7 12.4a9.5 9.5 0 0 1 12.6 0 M9 15.7a5 5 0 0 1 6 0 M4 4l16 16")
        d("M10.7 19a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0z")
        }
    }
}

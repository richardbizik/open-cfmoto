package dev.coletz.opencfmoto

import android.content.Context

/**
 * User-tunable Android Auto crop, persisted across sessions. The dash has no usable input
 * (docs/01 §7.5) so the AA top status area / bottom app-bar are dead space; cropping them lets the
 * map fill more of the screen. Stored as whole-percent trims of the AA frame's top and bottom edges.
 *
 * A value of -1 means "unset — use the active [BikeProfile]'s [AaVideoSpec] default" (so a bike we
 * haven't tuned still gets a sensible crop, and CFDL16 stays uncropped). Once the user sets a value in
 * the crop settings dialog it overrides the profile default. Read by [VideoPipeline.configureBikeCanvas]
 * when it sizes the compositor, and applied live by the settings dialog via [VideoPipeline.setCrop].
 */
object CropPrefs {
    private const val PREFS = "opencfmoto_crop"
    private const val KEY_TOP = "crop_top_pct"
    private const val KEY_BOTTOM = "crop_bottom_pct"

    /** Max trim per edge the UI allows (keeps top+bottom well under 100%). */
    const val MAX_PCT = 45

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Saved override percent for the edge, or -1 if unset. */
    fun topPct(c: Context): Int = prefs(c).getInt(KEY_TOP, -1)
    fun bottomPct(c: Context): Int = prefs(c).getInt(KEY_BOTTOM, -1)

    fun setTopPct(c: Context, v: Int) = prefs(c).edit().putInt(KEY_TOP, v.coerceIn(0, MAX_PCT)).apply()
    fun setBottomPct(c: Context, v: Int) = prefs(c).edit().putInt(KEY_BOTTOM, v.coerceIn(0, MAX_PCT)).apply()

    /** Effective fraction for the edge: the saved override if set, else [default] (from the profile). */
    fun topFraction(c: Context, default: Float): Float =
        topPct(c).let { if (it < 0) default else it / 100f }
    fun bottomFraction(c: Context, default: Float): Float =
        bottomPct(c).let { if (it < 0) default else it / 100f }

    /** The percent to show in the settings UI: the override if set, else the profile default as percent. */
    fun displayTopPct(c: Context, default: Float): Int =
        topPct(c).let { if (it < 0) Math.round(default * 100) else it }
    fun displayBottomPct(c: Context, default: Float): Int =
        bottomPct(c).let { if (it < 0) Math.round(default * 100) else it }
}

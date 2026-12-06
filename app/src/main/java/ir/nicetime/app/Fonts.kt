package ir.nicetime.app

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

fun vazirTypography(): Typography {
    val d = Typography()
    return Typography(
        displayLarge = d.displayLarge.copy(fontFamily = Vazir),
        displayMedium = d.displayMedium.copy(fontFamily = Vazir),
        displaySmall = d.displaySmall.copy(fontFamily = Vazir),
        headlineLarge = d.headlineLarge.copy(fontFamily = Vazir),
        headlineMedium = d.headlineMedium.copy(fontFamily = Vazir),
        headlineSmall = d.headlineSmall.copy(fontFamily = Vazir),
        titleLarge = d.titleLarge.copy(fontFamily = Vazir),
        titleMedium = d.titleMedium.copy(fontFamily = Vazir),
        titleSmall = d.titleSmall.copy(fontFamily = Vazir),
        bodyLarge = d.bodyLarge.copy(fontFamily = Vazir),
        bodyMedium = d.bodyMedium.copy(fontFamily = Vazir),
        bodySmall = d.bodySmall.copy(fontFamily = Vazir),
        labelLarge = d.labelLarge.copy(fontFamily = Vazir),
        labelMedium = d.labelMedium.copy(fontFamily = Vazir),
        labelSmall = d.labelSmall.copy(fontFamily = Vazir)
    )
}

object Haptic {
    fun tick(c: Context) {
        val v = c.getSystemService(Vibrator::class.java) ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createOneShot(30, if (v.hasAmplitudeControl()) 220 else VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

package com.gunlukgelisim.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.gunlukgelisim.app.ui.theme.LocalIsDarkTheme

enum class Category(
    val displayName: String,
    val icon: ImageVector,
    val color: Color,
    val darkColor: Color,
    val motivationMessages: List<String>
) {
    BESLENME(
        displayName = "Beslenme",
        icon = Icons.Rounded.Restaurant,
        color = Color(0xFFD97706),
        darkColor = Color(0xFFF3B363),
        motivationMessages = listOf(
            "Vücudunu dengeli bir öğünle besleme zamanı.",
            "Enerjini tazelemek için güzel bir mola ver.",
            "Sağlıklı bir öğün günün geri kalanını kolaylaştırır.",
            "Yavaş ve keyifle beslenmeyi unutma."
        )
    ),
    HAREKET(
        displayName = "Hareket",
        icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
        color = Color(0xFF059669),
        darkColor = Color(0xFF6DD3A8),
        motivationMessages = listOf(
            "Kısa bir esneme ve yürüyüş zihnini hemen açar.",
            "Ayağa kalk, omuzlarını rahatlat ve biraz hareket et.",
            "Beş dakikalık hareket bile kan dolaşımını canlandırır.",
            "Masadan kalkıp bedenine nefes aldırma vakti."
        )
    ),
    SPOR(
        displayName = "Spor",
        icon = Icons.Rounded.FitnessCenter,
        color = Color(0xFFDC2626),
        darkColor = Color(0xFFF08B8B),
        motivationMessages = listOf(
            "Bugünkü antrenmanla gücüne güç katma zamanı.",
            "Başlamak en zor kısmı; ilk adımı at, gerisi gelir.",
            "Düzenli hareket uzun vadede en büyük yatırımın.",
            "Bedenini güçlendirmek için harika bir saat."
        )
    ),
    IS(
        displayName = "İş",
        icon = Icons.Rounded.Work,
        color = Color(0xFF2563EB),
        darkColor = Color(0xFF82B4F8),
        motivationMessages = listOf(
            "Odaklan ve öncelikli adımlarla ilerle.",
            "Küçük ama kararlı adımlar büyük sonuçlar getirir.",
            "Bugünkü emeğini kayıt altına alma zamanı.",
            "Verimli bir çalışma temposu için hazırsın."
        )
    ),
    OZEL(
        displayName = "Özel",
        icon = Icons.Rounded.Star,
        color = Color(0xFF7C3AED),
        darkColor = Color(0xFFB79CF7),
        motivationMessages = listOf(
            "Kendine ayırdığın özel zamanın tadını çıkar.",
            "Seni mutlu eden aktiviteye şimdi yer aç.",
            "Günün koşturmasında kendine küçük bir ödül ver.",
            "Bu saat sadece sana ait, keyfini çıkar."
        )
    ),
    GELISIM(
        displayName = "Gelişim",
        icon = Icons.Rounded.AutoStories,
        color = Color(0xFF0D9488),
        darkColor = Color(0xFF6CD1C7),
        motivationMessages = listOf(
            "Her gün biraz öğrenmek yıl sonunda büyük fark yaratır.",
            "Birkaç sayfa ya da yeni bir fikirle ufkunu genişlet.",
            "Bugün kendine yeni bir bilgi armağan et.",
            "Sessiz bir köşe ve odaklı gelişim zamanı."
        )
    ),
    BAKIM(
        displayName = "Bakım",
        icon = Icons.Rounded.Spa,
        color = Color(0xFFDB2777),
        darkColor = Color(0xFFEC8CB7),
        motivationMessages = listOf(
            "Günü sakin ve özenli bir bakımla kapat.",
            "Kendine gösterdiğin özen yarının enerjisidir.",
            "Rahatla, yavaşla ve bakım rutinini tamamla.",
            "İyi bir uyku için bedenini dinlenmeye hazırla."
        )
    ),
    KENDI(
        displayName = "Kendi görevim",
        icon = Icons.Rounded.AutoAwesome,
        color = Color(0xFF0D9488),
        darkColor = Color(0xFF6CD1C7),
        motivationMessages = listOf(
            "Küçük bir adım, büyük bir fark.",
            "Bugün kendine verdiğin sözü tutma zamanı.",
            "Düzenli alışkanlıklar seni hedefine taşır.",
            "Şimdi başlamak için harika bir an.",
            "Her tamamladığın görev seni bir adım ileri taşır."
        )
    );

    val statsDisplayName: String
        get() = if (this == KENDI) "Kendi görevlerim" else displayName

    fun colorFor(darkTheme: Boolean): Color = if (darkTheme) darkColor else color

    @Composable
    fun themedColor(): Color = colorFor(LocalIsDarkTheme.current)

    fun randomMotivation(): String = motivationMessages.random()
}

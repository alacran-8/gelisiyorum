package com.gunlukgelisim.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CustomIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

data class CustomColorOption(
    val key: String,
    val label: String,
    val lightColor: Color,
    val darkColor: Color
) {
    fun colorFor(isDark: Boolean): Color = if (isDark) darkColor else lightColor
}

object CustomTaskStyle {

    const val DEFAULT_ICON_KEY = "star"
    const val DEFAULT_COLOR_KEY = "teal"

    val icons: List<CustomIconOption> = listOf(
        CustomIconOption("book", "Kitap", Icons.AutoMirrored.Rounded.MenuBook),
        CustomIconOption("water", "Su", Icons.Rounded.WaterDrop),
        CustomIconOption("medicine", "İlaç", Icons.Rounded.Medication),
        CustomIconOption("walk", "Yürüyüş", Icons.AutoMirrored.Rounded.DirectionsWalk),
        CustomIconOption("music", "Müzik", Icons.Rounded.MusicNote),
        CustomIconOption("language", "Dil", Icons.Rounded.Translate),
        CustomIconOption("code", "Kod", Icons.Rounded.Code),
        CustomIconOption("plant", "Bitki", Icons.Rounded.LocalFlorist),
        CustomIconOption("pet", "Evcil hayvan", Icons.Rounded.Pets),
        CustomIconOption("cleaning", "Temizlik", Icons.Rounded.CleaningServices),
        CustomIconOption("shopping", "Alışveriş", Icons.Rounded.ShoppingCart),
        CustomIconOption("phone", "Telefon", Icons.Rounded.Phone),
        CustomIconOption("meditation", "Meditasyon", Icons.Rounded.SelfImprovement),
        CustomIconOption("sleep", "Uyku", Icons.Rounded.Hotel),
        CustomIconOption("bike", "Bisiklet", Icons.AutoMirrored.Rounded.DirectionsBike),
        CustomIconOption("photo", "Fotoğraf", Icons.Rounded.PhotoCamera),
        CustomIconOption("write", "Yazı", Icons.Rounded.Edit),
        CustomIconOption("money", "Para", Icons.Rounded.AccountBalanceWallet),
        CustomIconOption("heart", "Kalp", Icons.Rounded.Favorite),
        CustomIconOption("star", "Yıldız", Icons.Rounded.Star),
        CustomIconOption("sun", "Güneş", Icons.Rounded.WbSunny),
        CustomIconOption("moon", "Ay", Icons.Rounded.DarkMode),
        CustomIconOption("coffee", "Kahve", Icons.Rounded.LocalCafe),
        CustomIconOption("food", "Yemek", Icons.Rounded.Restaurant)
    )

    val colors: List<CustomColorOption> = listOf(
        CustomColorOption("emerald", "Yeşil", Color(0xFF059669), Color(0xFF6DD3A8)),
        CustomColorOption("teal", "Turkuaz", Color(0xFF0D9488), Color(0xFF6CD1C7)),
        CustomColorOption("blue", "Mavi", Color(0xFF2563EB), Color(0xFF82B4F8)),
        CustomColorOption("indigo", "Çivit", Color(0xFF4F46E5), Color(0xFFA5B4FC)),
        CustomColorOption("purple", "Mor", Color(0xFF7C3AED), Color(0xFFB79CF7)),
        CustomColorOption("pink", "Gül", Color(0xFFDB2777), Color(0xFFEC8CB7)),
        CustomColorOption("red", "Mercan", Color(0xFFDC2626), Color(0xFFF08B8B)),
        CustomColorOption("amber", "Amber", Color(0xFFD97706), Color(0xFFF3B363))
    )

    private val iconsByKey: Map<String, CustomIconOption> = icons.associateBy { it.key }
    private val colorsByKey: Map<String, CustomColorOption> = colors.associateBy { it.key }

    fun iconFor(key: String?): ImageVector =
        key?.let { iconsByKey[it]?.icon } ?: Category.KENDI.icon

    fun colorFor(key: String?, isDark: Boolean): Color =
        key?.let { colorsByKey[it]?.colorFor(isDark) } ?: Category.KENDI.colorFor(isDark)
}

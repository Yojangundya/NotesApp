package com.example.capacenotes.ui.util

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.ui.theme.CardAmber
import com.example.capacenotes.ui.theme.CardAmberDark
import com.example.capacenotes.ui.theme.CardLavender
import com.example.capacenotes.ui.theme.CardLavenderDark
import com.example.capacenotes.ui.theme.CardRose
import com.example.capacenotes.ui.theme.CardRoseDark
import com.example.capacenotes.ui.theme.CardSage
import com.example.capacenotes.ui.theme.CardSageDark
import com.example.capacenotes.ui.theme.CardSky
import com.example.capacenotes.ui.theme.CardSkyDark
import com.example.capacenotes.ui.theme.DarkError
import com.example.capacenotes.ui.theme.LightError
import com.example.capacenotes.ui.theme.LightPrimary
import com.example.capacenotes.ui.theme.OnCard
import com.example.capacenotes.ui.theme.OnCardDark
import com.example.capacenotes.ui.theme.OnCardMuted
import com.example.capacenotes.ui.theme.OnCardMutedDark
import com.example.capacenotes.ui.theme.SuccessGreen
import com.example.capacenotes.ui.theme.WarningAmber

data class CategoryColorPalette(
    val key: String,
    val label: String,
    val lightBackground: Color,
    val darkBackground: Color,
    val lightIconTint: Color,
    val darkIconTint: Color
)

object CategoryVisuals {

    val colorOptions = listOf(
        CategoryColorPalette(
            key = "lavender",
            label = "Iris",
            lightBackground = CardLavender,
            darkBackground = CardLavenderDark,
            lightIconTint = Color(0xFF6D28D9),
            darkIconTint = Color(0xFFC4B5FD)
        ),
        CategoryColorPalette(
            key = "sage",
            label = "Mint",
            lightBackground = CardSage,
            darkBackground = CardSageDark,
            lightIconTint = SuccessGreen,
            darkIconTint = Color(0xFF6EE7B7)
        ),
        CategoryColorPalette(
            key = "amber",
            label = "Sand",
            lightBackground = CardAmber,
            darkBackground = CardAmberDark,
            lightIconTint = WarningAmber,
            darkIconTint = Color(0xFFFCD34D)
        ),
        CategoryColorPalette(
            key = "rose",
            label = "Blush",
            lightBackground = CardRose,
            darkBackground = CardRoseDark,
            lightIconTint = LightError,
            darkIconTint = DarkError
        ),
        CategoryColorPalette(
            key = "sky",
            label = "Sky",
            lightBackground = CardSky,
            darkBackground = CardSkyDark,
            lightIconTint = Color(0xFF0284C7),
            darkIconTint = Color(0xFF7DD3FC)
        ),
        CategoryColorPalette(
            key = "teal",
            label = "Teal",
            lightBackground = Color(0xFFCCFBF1),
            darkBackground = Color(0xFF133A37),
            lightIconTint = LightPrimary,
            darkIconTint = Color(0xFF5EEAD4)
        ),
        CategoryColorPalette(
            key = "coral",
            label = "Coral",
            lightBackground = Color(0xFFFFEDD5),
            darkBackground = Color(0xFF3E2417),
            lightIconTint = Color(0xFFEA580C),
            darkIconTint = Color(0xFFFDBA74)
        ),
        CategoryColorPalette(
            key = "indigo",
            label = "Cobalt",
            lightBackground = Color(0xFFDBEAFE),
            darkBackground = Color(0xFF1B2B4B),
            lightIconTint = Color(0xFF2563EB),
            darkIconTint = Color(0xFF93C5FD)
        ),
        CategoryColorPalette(
            key = "lime",
            label = "Meadow",
            lightBackground = Color(0xFFECFCCB),
            darkBackground = Color(0xFF243518),
            lightIconTint = Color(0xFF4D7C0F),
            darkIconTint = Color(0xFFBEF264)
        ),
        CategoryColorPalette(
            key = "plum",
            label = "Orchid",
            lightBackground = Color(0xFFF5D0FE),
            darkBackground = Color(0xFF3A1D42),
            lightIconTint = Color(0xFFA21CAF),
            darkIconTint = Color(0xFFF0ABFC)
        ),
        CategoryColorPalette(
            key = "cyan",
            label = "Aqua",
            lightBackground = Color(0xFFCFFAFE),
            darkBackground = Color(0xFF16353D),
            lightIconTint = Color(0xFF0891B2),
            darkIconTint = Color(0xFF67E8F9)
        ),
        CategoryColorPalette(
            key = "berry",
            label = "Berry",
            lightBackground = Color(0xFFFCE7F3),
            darkBackground = Color(0xFF3D1C2E),
            lightIconTint = Color(0xFFDB2777),
            darkIconTint = Color(0xFFF9A8D4)
        ),
        CategoryColorPalette(
            key = "gold",
            label = "Sunbeam",
            lightBackground = Color(0xFFFEF9C3),
            darkBackground = Color(0xFF373215),
            lightIconTint = Color(0xFFCA8A04),
            darkIconTint = Color(0xFFFDE047)
        ),
        CategoryColorPalette(
            key = "emerald",
            label = "Seafoam",
            lightBackground = Color(0xFFD1FAE5),
            darkBackground = Color(0xFF14352A),
            lightIconTint = Color(0xFF059669),
            darkIconTint = Color(0xFF6EE7B7)
        ),
        CategoryColorPalette(
            key = "terracotta",
            label = "Terracotta",
            lightBackground = Color(0xFFFEE2E2),
            darkBackground = Color(0xFF3B1D1D),
            lightIconTint = Color(0xFFB91C1C),
            darkIconTint = Color(0xFFFCA5A5)
        ),
        CategoryColorPalette(
            key = "slate",
            label = "Pebble",
            lightBackground = Color(0xFFE2E8F0),
            darkBackground = Color(0xFF242D3C),
            lightIconTint = Color(0xFF475569),
            darkIconTint = Color(0xFFCBD5E1)
        )
    )

    fun colorKeyForCategory(categoryName: String, categories: List<CategoryEntity>): String {
        val matched = categories.firstOrNull { it.name.equals(categoryName, ignoreCase = true) }
        if (matched != null) return matched.colorKey

        return when (categoryName.lowercase()) {
            "personal" -> "lavender"
            "work" -> "sage"
            "ideas" -> "amber"
            "important" -> "rose"
            else -> {
                val keys = colorOptions.map { it.key }
                keys[kotlin.math.abs(categoryName.lowercase().hashCode()) % keys.size]
            }
        }
    }

    fun labelForColorKey(colorKey: String): String {
        return colorOptions.firstOrNull { it.key == colorKey }?.label ?: "Sky"
    }

    @Composable
    fun cardBackgroundColor(colorKey: String): Color {
        val dark = isSystemInDarkTheme()
        val palette = colorOptions.firstOrNull { it.key == colorKey } ?: colorOptions.first()
        return if (dark) palette.darkBackground else palette.lightBackground
    }

    @Composable
    fun iconTintColor(colorKey: String): Color {
        val dark = isSystemInDarkTheme()
        val palette = colorOptions.firstOrNull { it.key == colorKey } ?: colorOptions.first()
        return if (dark) palette.darkIconTint else palette.lightIconTint
    }

    @Composable
    fun cardPrimaryTextColor(): Color = if (isSystemInDarkTheme()) OnCardDark else OnCard

    @Composable
    fun cardMutedTextColor(): Color = if (isSystemInDarkTheme()) OnCardMutedDark else OnCardMuted

    fun iconForKey(iconKey: String): ImageVector = when (iconKey) {
        "person" -> Icons.Outlined.Person
        "work" -> Icons.Outlined.WorkOutline
        "lightbulb" -> Icons.Outlined.Lightbulb
        "star" -> Icons.Outlined.StarOutline
        else -> Icons.AutoMirrored.Outlined.Label
    }

    fun nextColorKey(usedColorKeys: Collection<String>): String {
        val usedSet = usedColorKeys.map { it.lowercase() }.toSet()
        val unused = colorOptions.firstOrNull { it.key !in usedSet }
        return unused?.key ?: colorOptions[usedColorKeys.size % colorOptions.size].key
    }
}

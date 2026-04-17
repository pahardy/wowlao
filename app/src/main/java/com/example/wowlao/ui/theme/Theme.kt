package com.example.wowlao.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LaoColorScheme = darkColorScheme(
    primary          = LaoGold,
    onPrimary        = LaoDark,
    background       = LaoDark,
    onBackground     = LaoCream,
    surface          = LaoDarkSurf,
    onSurface        = LaoCream,
    secondary        = LaoGoldLight,
    onSecondary      = LaoDark,
    error            = LaoError,
    onError          = LaoCream,
)

@Composable
fun WowLaoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LaoColorScheme,
        typography  = Typography,
        content     = content
    )
}

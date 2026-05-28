package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val HorrorColorScheme = darkColorScheme(
  primary = CrimsonDread,
  secondary = TerrorRed,
  tertiary = PhantasmGold,
  background = DeepObsidian,
  surface = DarkAsylum,
  onPrimary = BoneWhite,
  onSecondary = BoneWhite,
  onTertiary = DeepObsidian,
  onBackground = BoneWhite,
  onSurface = BoneWhite,
  surfaceVariant = DarkAsylum,
  onSurfaceVariant = BoneWhite,
  outline = GhastlyGray
)

private val LightHorrorColorScheme = lightColorScheme(
  primary = TerrorRed,
  secondary = CrimsonDread,
  tertiary = PhantasmGold,
  background = ParchmentBackground,
  surface = ParchmentSurface,
  onPrimary = BoneWhite,
  onSecondary = BoneWhite,
  onTertiary = DeepObsidian,
  onBackground = CharcoalDread,
  onSurface = CharcoalDread,
  surfaceVariant = ParchmentBackground,
  onSurfaceVariant = CharcoalDread,
  outline = GhastlyGray
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Normal Light vs Night Dark mode
  dynamicColor: Boolean = false, // Disable dynamic content scheme to keep blood red identity
  content: @Composable () -> Unit,
) {
  val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val context = LocalContext.current
    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    if (darkTheme) HorrorColorScheme else LightHorrorColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}


package dev.kevin.kevbazar.ui.text

import androidx.compose.runtime.Composable
import dev.kevin.kevbazar.domain.text.Line
import dev.kevin.kevbazar.domain.text.Voice
import dev.kevin.kit.ui.i18n.LocalAppLanguage

/** Une phrase de Babou, rédigée dans la langue affichée (grammaire de chaque langue : voir [Voice]). */
@Composable
fun say(line: Line): String = Voice.of(LocalAppLanguage.current).say(line)

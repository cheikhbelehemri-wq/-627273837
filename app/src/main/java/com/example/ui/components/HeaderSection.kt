package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AcademicLevel
import com.example.data.EducationCycle
import com.example.ui.theme.HeaderBadgeAmber
import com.example.ui.theme.HeaderEndDark
import com.example.ui.theme.HeaderEndLight
import com.example.ui.theme.HeaderMidDark
import com.example.ui.theme.HeaderMidLight
import com.example.ui.theme.HeaderStartDark
import com.example.ui.theme.HeaderStartLight
import com.example.ui.theme.HeroIndigoOrb
import com.example.ui.theme.HeroTealOrb
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderSection(
  isDark: Boolean,
  currentCycle: EducationCycle,
  currentLevel: AcademicLevel,
  availableLevels: List<AcademicLevel>,
  onToggleTheme: () -> Unit,
  onSelectCycle: (EducationCycle) -> Unit,
  onSelectLevel: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showLevelSheet by remember { mutableStateOf(false) }
  val haptics = LocalHapticFeedback.current

  val startColor by
    animateColorAsState(
      targetValue = if (isDark) HeaderStartDark else HeaderStartLight,
      animationSpec = tween(420),
      label = "header_start",
    )
  val midColor by
    animateColorAsState(
      targetValue = if (isDark) HeaderMidDark else HeaderMidLight,
      animationSpec = tween(420),
      label = "header_mid",
    )
  val endColor by
    animateColorAsState(
      targetValue = if (isDark) HeaderEndDark else HeaderEndLight,
      animationSpec = tween(420),
      label = "header_end",
    )

  // Ambient subtle drifting orbs for luxury depth
  val infiniteTransition = rememberInfiniteTransition(label = "hero_ambient")
  val phase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
      label = "hero_orb_phase",
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
        .background(brush = Brush.linearGradient(colors = listOf(startColor, midColor, endColor))),
  ) {
    // Atmospheric Canvas Orbs & Subtle Wave
    Canvas(modifier = Modifier.matchParentSize()) {
      val w = size.width
      val h = size.height
      val orb1Center =
        Offset(
          x = w * 0.18f + cos(phase) * (w * 0.05f),
          y = h * 0.25f + sin(phase) * (h * 0.08f),
        )
      val orb2Center =
        Offset(
          x = w * 0.85f + sin(phase) * (w * 0.04f),
          y = h * 0.72f + cos(phase) * (h * 0.06f),
        )

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(HeroTealOrb.copy(alpha = 0.24f), Color.Transparent),
            center = orb1Center,
            radius = w * 0.45f,
          ),
        radius = w * 0.45f,
        center = orb1Center,
      )

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(HeroIndigoOrb.copy(alpha = 0.28f), Color.Transparent),
            center = orb2Center,
            radius = w * 0.50f,
          ),
        radius = w * 0.50f,
        center = orb2Center,
      )

      // Delicate bottom highlight curve
      val wavePath =
        Path().apply {
          moveTo(0f, h * 0.86f)
          cubicTo(w * 0.35f, h * 0.72f, w * 0.68f, h * 0.98f, w, h * 0.80f)
          lineTo(w, h)
          lineTo(0f, h)
          close()
        }
      drawPath(wavePath, color = Color.White.copy(alpha = 0.04f))
    }

    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .widthIn(max = 960.dp)
          .align(Alignment.Center)
          .padding(horizontal = 18.dp)
          .padding(top = 14.dp, bottom = 20.dp),
    ) {
      // Top Bar: Glassmorphic 3D Crest + Clean Title + Theme Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            shadowElevation = 6.dp,
            modifier = Modifier.size(52.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_academic_crest_1797010499051),
              contentDescription = stringResource(R.string.cd_app_logo),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(text = "🇩🇿", style = MaterialTheme.typography.labelSmall)
              Text(
                text = stringResource(R.string.header_badge),
                style = MaterialTheme.typography.labelSmall,
                color = HeaderBadgeAmber.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.header_title),
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Theme Toggle Button
        Surface(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleTheme()
          },
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.13f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .size(46.dp)
              .testTag("theme_toggle_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
              targetState = isDark,
              transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.55f)))
                  .togetherWith(fadeOut(tween(160)) + scaleOut(targetScale = 0.6f))
              },
              label = "theme_icon_morph",
            ) { dark ->
              Icon(
                imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = if (dark) HeaderBadgeAmber else Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Fluid Segmented Cycle Selector
      SegmentedCycleSelector(
        selectedCycle = currentCycle,
        isDark = isDark,
        onSelectCycle = { cycle ->
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onSelectCycle(cycle)
        },
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Clean Level Selector Pill
      Surface(
        onClick = { showLevelSheet = true },
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = if (isDark) 0.10f else 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("level_selector_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              tint = HeaderBadgeAmber,
              modifier = Modifier.size(19.dp),
            )
            AnimatedContent(
              targetState = currentLevel.name,
              transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically { it / 3 })
                  .togetherWith(fadeOut(tween(150)) + slideOutVertically { -it / 3 })
              },
              label = "level_name_transition",
            ) { levelName ->
              Text(
                text = levelName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = stringResource(R.string.cd_select_level),
            tint = Color.White.copy(alpha = 0.8f),
          )
        }
      }
    }
  }

  if (showLevelSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showLevelSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      ) {
        Text(
          text = stringResource(R.string.sheet_levels_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = currentCycle.displayName,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(availableLevels, key = { it.id }) { level ->
            val isSelected = level.id == currentLevel.id
            Surface(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectLevel(level.id)
                showLevelSheet = false
              },
              shape = RoundedCornerShape(16.dp),
              color =
                if (isSelected) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
              border =
                if (isSelected) {
                  BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                  null
                },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = level.name,
                  style = MaterialTheme.typography.titleMedium,
                  color =
                    if (isSelected) {
                      MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                  modifier = Modifier.weight(1f),
                )
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SegmentedCycleSelector(
  selectedCycle: EducationCycle,
  isDark: Boolean,
  onSelectCycle: (EducationCycle) -> Unit,
) {
  val cycles = EducationCycle.entries
  val selectedIndex = cycles.indexOf(selectedCycle).coerceAtLeast(0)

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = if (isDark) 0.42f else 0.24f))
        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
        .padding(4.dp),
  ) {
    val tabWidth = maxWidth / cycles.size
    val indicatorOffset by
      animateDpAsState(
        targetValue = tabWidth * selectedIndex,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "cycle_indicator_offset",
      )

    Box(
      modifier =
        Modifier
          .offset(x = indicatorOffset)
          .width(tabWidth)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDark) MaterialTheme.colorScheme.primary else Color.White),
    )

    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
      cycles.forEach { cycle ->
        val isSelected = cycle == selectedCycle
        val textColor by
          animateColorAsState(
            targetValue =
              when {
                isSelected && !isDark -> MaterialTheme.colorScheme.primary
                isSelected && isDark -> Color.White
                else -> Color.White.copy(alpha = 0.88f)
              },
            animationSpec = tween(220),
            label = "cycle_tab_text",
          )

        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(12.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onSelectCycle(cycle) },
              )
              .testTag("cycle_tab_${cycle.key}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = cycle.shortName,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
          )
        }
      }
    }
  }
}

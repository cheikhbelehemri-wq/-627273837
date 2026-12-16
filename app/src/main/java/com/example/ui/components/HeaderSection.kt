package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AcademicLevel
import com.example.data.EducationCycle
import com.example.data.Trimester
import com.example.ui.theme.HeaderBadgeAmber
import com.example.ui.theme.HeaderEndDark
import com.example.ui.theme.HeaderEndLight
import com.example.ui.theme.HeaderMidDark
import com.example.ui.theme.HeaderMidLight
import com.example.ui.theme.HeaderStartDark
import com.example.ui.theme.HeaderStartLight
import com.example.ui.theme.HeroIndigoOrb
import com.example.ui.theme.HeroTealOrb

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderSection(
  isDark: Boolean,
  currentCycle: EducationCycle,
  currentTrimester: Trimester,
  currentLevel: AcademicLevel,
  availableLevels: List<AcademicLevel>,
  onToggleTheme: () -> Unit,
  onSelectCycle: (EducationCycle) -> Unit,
  onSelectTrimester: (Trimester) -> Unit,
  onSelectLevel: (String) -> Unit,
  onOpenTargetExam: () -> Unit,
  onOpenOfficialExam: () -> Unit,
  onOpenAnnualHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showLevelSheet by remember { mutableStateOf(false) }
  val haptics = LocalHapticFeedback.current

  val startColor = if (isDark) HeaderStartDark else HeaderStartLight
  val midColor = if (isDark) HeaderMidDark else HeaderMidLight
  val endColor = if (isDark) HeaderEndDark else HeaderEndLight

  val infiniteTransition = rememberInfiniteTransition(label = "hero_ambient_transition")
  val ambientPulse =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "hero_ambient_pulse",
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
        .background(brush = Brush.linearGradient(colors = listOf(startColor, midColor, endColor)))
        .drawBehind {
          val p = ambientPulse.value
          val w = size.width
          val h = size.height
          val orb1Center = Offset(x = w * (0.16f + p * 0.06f), y = h * (0.22f + p * 0.06f))
          val orb2Center = Offset(x = w * (0.86f - p * 0.05f), y = h * (0.74f - p * 0.06f))
          val orb1Radius = (w * (0.42f + p * 0.08f)).coerceAtLeast(1f)
          val orb2Radius = (w * (0.52f - p * 0.06f)).coerceAtLeast(1f)
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(HeroTealOrb.copy(alpha = 0.18f + p * 0.12f), Color.Transparent),
                center = orb1Center,
                radius = orb1Radius,
              ),
            radius = orb1Radius,
            center = orb1Center,
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(HeroIndigoOrb.copy(alpha = 0.30f - p * 0.10f), Color.Transparent),
                center = orb2Center,
                radius = orb2Radius,
              ),
            radius = orb2Radius,
            center = orb2Center,
          )
          val wavePath =
            Path().apply {
              moveTo(0f, h * 0.86f)
              cubicTo(w * 0.35f, h * (0.72f + p * 0.04f), w * 0.68f, h * (0.98f - p * 0.04f), w, h * 0.80f)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }
          drawPath(wavePath, color = Color.White.copy(alpha = 0.045f))
        },
  ) {

    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .widthIn(max = 960.dp)
          .align(Alignment.Center)
          .padding(horizontal = 16.dp)
          .padding(top = 14.dp, bottom = 18.dp),
    ) {
      // Top Bar: Clean Leading Title + Theme Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Theme Toggle Button
        val themeInteraction = remember { MutableInteractionSource() }
        val themePressed by themeInteraction.collectIsPressedAsState()
        val themeScale by
          animateFloatAsState(
            targetValue = if (themePressed) 0.90f else 1f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
            label = "theme_btn_scale",
          )
        Surface(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleTheme()
          },
          interactionSource = themeInteraction,
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.13f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
          modifier =
            Modifier
              .graphicsLayer {
                scaleX = themeScale
                scaleY = themeScale
              }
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

      Spacer(modifier = Modifier.height(16.dp))

      // Fluid Segmented Cycle Selector
      SegmentedCycleSelector(
        selectedCycle = currentCycle,
        isDark = isDark,
        onSelectCycle = { cycle ->
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onSelectCycle(cycle)
        },
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Clean Level Selector Pill
      val levelInteraction = remember { MutableInteractionSource() }
      val levelPressed by levelInteraction.collectIsPressedAsState()
      val levelScale by
        animateFloatAsState(
          targetValue = if (levelPressed) 0.975f else 1f,
          animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
          label = "level_btn_scale",
        )
      val levelChevronRotation by
        animateFloatAsState(
          targetValue = if (showLevelSheet) 180f else 0f,
          animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
          label = "level_chevron",
        )
      Surface(
        onClick = { showLevelSheet = true },
        interactionSource = levelInteraction,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = if (isDark) 0.10f else 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer {
              scaleX = levelScale
              scaleY = levelScale
            }
            .minimumInteractiveComponentSize()
            .testTag("level_selector_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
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
            modifier = Modifier.rotate(levelChevronRotation),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 3-Trimester Pill Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Trimester.entries.forEach { trimester ->
          val isSelected = trimester == currentTrimester
          val tabInteraction = remember(trimester) { MutableInteractionSource() }
          val tabPressed by tabInteraction.collectIsPressedAsState()
          val tabScale by
            animateFloatAsState(
              targetValue = if (tabPressed) 0.94f else 1f,
              animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
              label = "trimester_scale_${trimester.key}",
            )
          val tabBg by
            animateColorAsState(
              targetValue =
                if (isSelected) {
                  if (isDark) MaterialTheme.colorScheme.primary else Color.White
                } else {
                  Color.White.copy(alpha = if (isDark) 0.10f else 0.14f)
                },
              animationSpec = tween(220),
              label = "trimester_bg_${trimester.key}",
            )
          val tabTextColor by
            animateColorAsState(
              targetValue =
                when {
                  isSelected && !isDark -> MaterialTheme.colorScheme.primary
                  isSelected && isDark -> Color.White
                  else -> Color.White.copy(alpha = 0.9f)
                },
              animationSpec = tween(220),
              label = "trimester_fg_${trimester.key}",
            )
          Surface(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onSelectTrimester(trimester)
            },
            interactionSource = tabInteraction,
            shape = RoundedCornerShape(13.dp),
            color = tabBg,
            border =
              if (isSelected) {
                null
              } else {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
              },
            modifier =
              Modifier
                .weight(1f)
                .graphicsLayer {
                  scaleX = tabScale
                  scaleY = tabScale
                }
                .minimumInteractiveComponentSize()
                .testTag("trimester_tab_${trimester.key}"),
          ) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = trimester.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                color = tabTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Integrated Frosted Hero Tool Capsules (replaces stacked middle button bars)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroToolCapsule(
          icon = Icons.Rounded.TrackChanges,
          label = stringResource(R.string.tool_target_exam),
          tint = HeaderBadgeAmber,
          isDark = isDark,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenTargetExam()
          },
          testTag = "tool_target_exam_btn",
          modifier = Modifier.weight(1f),
        )
        HeroToolCapsule(
          icon = Icons.Rounded.HistoryEdu,
          label = stringResource(R.string.tool_official_exam),
          tint = Color(0xFF34D399),
          isDark = isDark,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenOfficialExam()
          },
          testTag = "tool_official_exam_btn",
          modifier = Modifier.weight(1f),
        )
        HeroToolCapsule(
          icon = Icons.Rounded.AutoGraph,
          label = stringResource(R.string.tool_annual_history),
          tint = Color(0xFF60A5FA),
          isDark = isDark,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenAnnualHistory()
          },
          testTag = "tool_annual_history_btn",
          modifier = Modifier.weight(1f),
        )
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
private fun HeroToolCapsule(
  icon: ImageVector,
  label: String,
  tint: Color,
  isDark: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1f,
      animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
      label = "hero_capsule_scale",
    )

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = CircleShape,
    color = Color.Black.copy(alpha = if (isDark) 0.34f else 0.22f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .minimumInteractiveComponentSize()
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(15.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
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
  var containerWidthPx by remember { mutableIntStateOf(0) }
  val density = LocalDensity.current
  val tabWidthPx = if (cycles.isNotEmpty()) containerWidthPx / cycles.size else 0
  val tabWidthDp = with(density) { tabWidthPx.toDp() }
  val indicatorOffsetPx by
    animateIntAsState(
      targetValue = tabWidthPx * selectedIndex,
      animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
      label = "cycle_indicator_offset",
    )

  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = if (isDark) 0.42f else 0.24f))
        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
        .padding(4.dp)
        .onSizeChanged { containerWidthPx = it.width },
  ) {
    if (tabWidthPx > 0) {
      Box(
        modifier =
          Modifier
            .offset { IntOffset(indicatorOffsetPx, 0) }
            .width(tabWidthDp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) MaterialTheme.colorScheme.primary else Color.White),
      )
    }

    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
      cycles.forEach { cycle ->
        val isSelected = cycle == selectedCycle
        val textColor =
          when {
            isSelected && !isDark -> MaterialTheme.colorScheme.primary
            isSelected && isDark -> Color.White
            else -> Color.White.copy(alpha = 0.88f)
          }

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

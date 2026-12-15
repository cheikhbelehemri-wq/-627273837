package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationCycle
import com.example.data.PrimaryCalculationMode
import com.example.ui.OptionalToggleItem

private val FormulaCardShape = RoundedCornerShape(20.dp)
private val FormulaIconShape = RoundedCornerShape(10.dp)
private val NoticeBannerShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormulaAndOptionalCard(
  cycle: EducationCycle,
  maxScoreInt: Int,
  primaryMode: PrimaryCalculationMode,
  tpOralEnabled: Boolean,
  projectsBonusEnabled: Boolean,
  isFirstYearT1Notice: Boolean,
  optionalToggles: List<OptionalToggleItem>,
  activeOptionalsCount: Int,
  onSetPrimaryMode: (PrimaryCalculationMode) -> Unit,
  onToggleTpOral: () -> Unit,
  onToggleProjectsBonus: () -> Unit,
  onToggleOptional: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  val haptics = LocalHapticFeedback.current
  val colorScheme = MaterialTheme.colorScheme
  val chevronRotation by
    animateFloatAsState(
      targetValue = if (expanded) 180f else 0f,
      animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
      label = "drawer_chevron",
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = FormulaCardShape,
    color = colorScheme.surface,
    border = BorderStroke(1.dp, colorScheme.outline),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              expanded = !expanded
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("formula_drawer_toggle"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(FormulaIconShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = null,
              tint = colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.formula_drawer_title),
              style = MaterialTheme.typography.titleMedium,
              color = colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val subText =
              if (cycle == EducationCycle.PRIMARY) {
                "${stringResource(R.string.scale_label_format, maxScoreInt)} • ${primaryMode.title}"
              } else {
                "${stringResource(R.string.scale_label_format, maxScoreInt)} • $activeOptionalsCount/${optionalToggles.size}"
              }
            Text(
              text = subText,
              style = MaterialTheme.typography.labelSmall,
              color = colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Icon(
          imageVector = Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.rotate(chevronRotation),
        )
      }

      if (isFirstYearT1Notice) {
        Surface(
          shape = NoticeBannerShape,
          color = colorScheme.tertiaryContainer.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, colorScheme.tertiary.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = colorScheme.tertiary,
              modifier = Modifier.padding(top = 1.dp).size(16.dp),
            )
            Text(
              text = stringResource(R.string.primary_1ap_t1_notice),
              style = MaterialTheme.typography.labelSmall,
              color = colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(tween(200)) + expandVertically(),
        exit = fadeOut(tween(150)) + shrinkVertically(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 14.dp),
        ) {
          HorizontalDivider(color = colorScheme.outline)
          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = cycle.officialRef,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              if (cycle == EducationCycle.PRIMARY) {
                primaryMode.subtitle
              } else {
                cycle.formulaDescription
              },
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.height(12.dp))

          if (cycle == EducationCycle.PRIMARY) {
            Text(
              text = stringResource(R.string.primary_mode_selector_title),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              PrimaryCalculationMode.entries.forEach { mode ->
                val selected = mode == primaryMode
                Surface(
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSetPrimaryMode(mode)
                  },
                  shape = NoticeBannerShape,
                  color =
                    if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  border =
                    BorderStroke(
                      1.dp,
                      if (selected) colorScheme.primary else colorScheme.outline,
                    ),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .testTag("primary_mode_${mode.key}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                      Text(
                        text = mode.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) colorScheme.primary else colorScheme.onSurface,
                      )
                      Text(
                        text = mode.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                      )
                    }
                    if (selected) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }

            if (primaryMode == PrimaryCalculationMode.EXAMS_ONLY) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = stringResource(R.string.primary_awakening_notice),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
              )
            }
          } else {
            SettingToggleRow(
              label = stringResource(R.string.tp_oral_toggle_label),
              checked = tpOralEnabled,
              onToggle = onToggleTpOral,
              testTag = "toggle_tp_oral",
            )
            Spacer(modifier = Modifier.height(6.dp))
            SettingToggleRow(
              label = stringResource(R.string.projects_toggle_label),
              checked = projectsBonusEnabled,
              onToggle = onToggleProjectsBonus,
              testTag = "toggle_projects_bonus",
            )
          }

          if (optionalToggles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = stringResource(R.string.optional_subjects_hint),
              style = MaterialTheme.typography.labelSmall,
              color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              optionalToggles.forEach { item ->
                OptionalSubjectChip(
                  item = item,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleOptional(item.id)
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingToggleRow(
  label: String,
  checked: Boolean,
  onToggle: () -> Unit,
  testTag: String,
) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    onClick = onToggle,
    shape = NoticeBannerShape,
    color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = colorScheme.onSurface,
        modifier = Modifier.weight(1f).padding(end = 8.dp),
      )
      Switch(
        checked = checked,
        onCheckedChange = { onToggle() },
      )
    }
  }
}

@Composable
private fun OptionalSubjectChip(
  item: OptionalToggleItem,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
      label = "chip_scale",
    )
  val bgColor =
    if (item.isActive) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    }
  val contentColor =
    if (item.isActive) {
      MaterialTheme.colorScheme.onPrimary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = CircleShape,
    color = bgColor,
    border =
      if (item.isActive) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .minimumInteractiveComponentSize()
        .testTag("optional_chip_${item.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      AnimatedContent(
        targetState = item.isActive,
        transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
        label = "chip_icon",
      ) { active ->
        Icon(
          imageVector = if (active) Icons.Rounded.Check else Icons.Rounded.Add,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(15.dp),
        )
      }
      Text(
        text = item.label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = contentColor,
      )
    }
  }
}

@Composable
fun SubjectsSectionHeader(
  autoAdvanceEnabled: Boolean,
  onToggleAutoAdvance: () -> Unit,
  onOpenFocusMode: () -> Unit,
  onFillDemo: () -> Unit,
  onResetAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val colorScheme = MaterialTheme.colorScheme
  var showOverflowMenu by remember { mutableStateOf(false) }

  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = stringResource(R.string.subjects_section_title),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = colorScheme.onSurface,
      modifier = Modifier.weight(1f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onToggleAutoAdvance()
        },
        shape = CircleShape,
        color =
          if (autoAdvanceEnabled) colorScheme.primaryContainer else colorScheme.surfaceVariant,
        border =
          BorderStroke(
            1.dp,
            if (autoAdvanceEnabled) colorScheme.primary.copy(alpha = 0.45f) else colorScheme.outline,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_advance_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (autoAdvanceEnabled) Icons.Rounded.Check else Icons.Rounded.Bolt,
            contentDescription = stringResource(R.string.cd_auto_advance),
            tint = if (autoAdvanceEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.auto_advance_label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (autoAdvanceEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onOpenFocusMode()
        },
        shape = CircleShape,
        color = colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("focus_mode_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CenterFocusStrong,
            contentDescription = stringResource(R.string.cd_focus_mode),
            tint = colorScheme.secondary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.focus_mode_label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.secondary,
          )
        }
      }

      Box {
        IconButton(
          onClick = { showOverflowMenu = true },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("subjects_overflow_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = stringResource(R.string.cd_more_actions),
            tint = colorScheme.onSurfaceVariant,
          )
        }
        DropdownMenu(
          expanded = showOverflowMenu,
          onDismissRequest = { showOverflowMenu = false },
        ) {
          DropdownMenuItem(
            text = { Text(stringResource(R.string.btn_demo_grades)) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = colorScheme.primary,
              )
            },
            onClick = {
              showOverflowMenu = false
              onFillDemo()
            },
            modifier = Modifier.testTag("demo_button"),
          )
          DropdownMenuItem(
            text = {
              Text(
                text = stringResource(R.string.btn_reset_all),
                color = colorScheme.error,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                tint = colorScheme.error,
              )
            },
            onClick = {
              showOverflowMenu = false
              onResetAll()
            },
            modifier = Modifier.testTag("reset_button"),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExemptRestoreStrip(
  inactiveOptionals: List<OptionalToggleItem>,
  onRestoreOptional: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current

  Surface(
    modifier = modifier.fillMaxWidth().testTag("exempt_restore_strip"),
    shape = NoticeBannerShape,
    color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(R.string.exempt_restore_label),
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        inactiveOptionals.forEach { item ->
          Surface(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onRestoreOptional(item.id)
            },
            shape = CircleShape,
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("restore_exempt_${item.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

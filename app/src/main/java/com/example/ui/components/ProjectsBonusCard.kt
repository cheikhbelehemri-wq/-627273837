package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProjectAndReadingBonus

private val BonusCardShape = RoundedCornerShape(22.dp)
private val BonusBadgeShape = RoundedCornerShape(10.dp)
private val BonusInputShape = RoundedCornerShape(13.dp)

@Composable
fun ProjectsBonusCard(
  bonus: ProjectAndReadingBonus,
  onProjectChange: (String) -> Unit,
  onReadingChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val hasBonus = bonus.totalBonusPoints > 0.0
  val accentColor = if (hasBonus) colorScheme.secondary else colorScheme.tertiary

  Surface(
    modifier = modifier.fillMaxWidth().testTag("projects_bonus_card"),
    shape = BonusCardShape,
    color = colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (hasBonus) colorScheme.secondary.copy(alpha = 0.45f) else colorScheme.outline,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(BonusBadgeShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.projects_bonus_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.projects_bonus_badge),
              style = MaterialTheme.typography.labelSmall,
              color = accentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Box(
          modifier =
            Modifier
              .clip(CircleShape)
              .background(if (hasBonus) colorScheme.secondaryContainer else colorScheme.surfaceVariant)
              .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Text(
            text = "+${bonus.formattedTotalBonus}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = if (hasBonus) colorScheme.secondary else colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        BonusScoreField(
          label = stringResource(R.string.field_project_score),
          value = bonus.projectText,
          bonusSubLabel = if (bonus.projectBonus > 0.0) "+${bonus.formattedProjectBonus}" else null,
          onValueChange = onProjectChange,
          imeAction = ImeAction.Next,
          testTag = "input_bonus_project",
          modifier = Modifier.weight(1f),
        )
        BonusScoreField(
          label = stringResource(R.string.field_reading_score),
          value = bonus.readingText,
          bonusSubLabel = if (bonus.readingBonus > 0.0) "+${bonus.formattedReadingBonus}" else null,
          onValueChange = onReadingChange,
          imeAction = ImeAction.Done,
          testTag = "input_bonus_reading",
          modifier = Modifier.weight(1f),
        )
      }

      AnimatedVisibility(
        visible = bonus.projectText.isNotBlank() || bonus.readingText.isNotBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Stars,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = stringResource(R.string.projects_bonus_added_format, bonus.formattedTotalBonus),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
          )
        }
      }
    }
  }
}

@Composable
private fun BonusScoreField(
  label: String,
  value: String,
  bonusSubLabel: String?,
  onValueChange: (String) -> Unit,
  imeAction: ImeAction,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val colorScheme = MaterialTheme.colorScheme
  val focusManager = LocalFocusManager.current
  val baseStyle = MaterialTheme.typography.titleMedium
  val textStyle =
    remember(baseStyle, colorScheme.onSurface) {
      baseStyle.copy(
        fontWeight = FontWeight.ExtraBold,
        color = colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
    }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (bonusSubLabel != null) {
        Text(
          text = bonusSubLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Black,
          color = colorScheme.secondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(46.dp)
          .clip(BonusInputShape)
          .background(if (isFocused) colorScheme.surface else colorScheme.surfaceVariant)
          .border(
            width = if (isFocused) 1.8.dp else 1.dp,
            color = if (isFocused) colorScheme.primary else colorScheme.outline.copy(alpha = 0.55f),
            shape = BonusInputShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (value.isEmpty()) {
        Text(
          text = "10+",
          style = MaterialTheme.typography.bodyMedium,
          color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
          textAlign = TextAlign.Center,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        cursorBrush = SolidColor(colorScheme.primary),
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .testTag(testTag),
      )
    }
  }
}

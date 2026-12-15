package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

private val ExportSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val ExportItemShape = RoundedCornerShape(18.dp)
private val ExportIconBoxShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportAndShareSheet(
  onExportPng: () -> Unit,
  onExportPdf: () -> Unit,
  onSaveSnapshot: () -> Unit,
  onShareText: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    shape = ExportSheetShape,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = stringResource(R.string.export_sheet_title),
        style = MaterialTheme.typography.titleLarge,
        color = colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))

      ExportActionTile(
        icon = Icons.Rounded.Image,
        tint = colorScheme.primary,
        bgTint = colorScheme.primaryContainer,
        title = stringResource(R.string.export_png_title),
        subtitle = stringResource(R.string.export_png_desc),
        testTag = "export_png_button",
        onClick = {
          onExportPng()
          onDismiss()
        },
      )

      ExportActionTile(
        icon = Icons.Rounded.PictureAsPdf,
        tint = colorScheme.error,
        bgTint = colorScheme.errorContainer,
        title = stringResource(R.string.export_pdf_title),
        subtitle = stringResource(R.string.export_pdf_desc),
        testTag = "export_pdf_button",
        onClick = {
          onExportPdf()
          onDismiss()
        },
      )

      ExportActionTile(
        icon = Icons.Rounded.BookmarkAdd,
        tint = colorScheme.secondary,
        bgTint = colorScheme.secondaryContainer,
        title = stringResource(R.string.export_save_snapshot_title),
        subtitle = stringResource(R.string.export_save_snapshot_desc),
        testTag = "export_save_snapshot_button",
        onClick = {
          onSaveSnapshot()
          onDismiss()
        },
      )

      ExportActionTile(
        icon = Icons.Rounded.Share,
        tint = colorScheme.tertiary,
        bgTint = colorScheme.tertiaryContainer,
        title = stringResource(R.string.export_share_text_title),
        subtitle = stringResource(R.string.export_share_text_desc),
        testTag = "export_share_text_button",
        onClick = {
          onShareText()
          onDismiss()
        },
      )
    }
  }
}

@Composable
private fun ExportActionTile(
  icon: ImageVector,
  tint: Color,
  bgTint: Color,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    shape = ExportItemShape,
    color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f)),
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(44.dp).clip(ExportIconBoxShape).background(bgTint),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tint,
          modifier = Modifier.size(22.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

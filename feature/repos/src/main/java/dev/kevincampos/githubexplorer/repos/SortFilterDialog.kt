package dev.kevincampos.githubexplorer.repos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.outlined.ForkRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.kevincampos.githubexplorer.domain.model.SortOption

@Composable
fun SortFilterDialog(
    initial: FilterState,
    onDismiss: () -> Unit,
    onApply: (FilterState) -> Unit,
) {
    var state by remember { mutableStateOf(initial) }

    Dialog(onDismissRequest = onDismiss) {
        SortFilterContent(
            state = state,
            onStateChange = { state = it },
            onDismiss = onDismiss,
            onApply = { onApply(state) },
        )
    }
}

@Composable
internal fun SortFilterContent(
    state: FilterState,
    onStateChange: (FilterState) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.dialog_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.dialog_close_content_description),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                stringResource(R.string.dialog_section_sort_by),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            SortRow(
                selected = state.sortOption,
                onSelect = { onStateChange(state.copy(sortOption = it)) },
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { onStateChange(FilterState()) },
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.dialog_reset_button)) }

                Button(
                    onClick = onApply,
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.dialog_apply_button)) }
            }
        }
    }
}

@Composable
private fun SortRow(
    selected: SortOption,
    onSelect: (SortOption) -> Unit,
) {
    val items =
        listOf(
            Triple(SortOption.STARS, Icons.Default.Star, "Stars"),
            Triple(SortOption.UPDATED, Icons.Default.Update, "Last Updated"),
            Triple(SortOption.FORKS, Icons.Outlined.ForkRight, "Forks"),
        )

    Column {
        items.forEach { (value, icon, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = null, onClick = { onSelect(value) }),
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                RadioButton(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SortFilterContentPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        SortFilterContent(
            state = FilterState(),
            onStateChange = {},
            onDismiss = {},
            onApply = {},
        )
    }
}

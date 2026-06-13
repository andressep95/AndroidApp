package com.example.androidapp.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidapp.domain.model.VehicleType

@Composable
fun StatCard(
    title: String,
    content: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    elevation: Dp = 2.dp,
) {
    Card(
        modifier  = modifier,
        colors    = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (icon != null) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    modifier           = Modifier.size(16.dp),
                    tint               = labelColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = labelColor)
            Text(content, style = MaterialTheme.typography.titleLarge, color = contentColor)
        }
    }
}

@Composable
fun LicensePlateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit = {},
    modifier: Modifier = Modifier,
    label: String = "Patente (ABCD12)",
    readOnly: Boolean = false,
) {
    val shape = MaterialTheme.shapes.small
    OutlinedTextField(
        value           = value,
        onValueChange   = onValueChange,
        readOnly        = readOnly,
        label           = { Text(label) },
        textStyle       = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 4.sp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        singleLine      = true,
        shape           = shape,
        colors          = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor    = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor       = MaterialTheme.colorScheme.primary,
            focusedContainerColor   = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier        = modifier
            .fillMaxWidth()
            .shadow(
                elevation    = 3.dp,
                shape        = shape,
                ambientColor = Color(0x18000000),
                spotColor    = Color(0x18000000),
            ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleTypeSelector(
    selected: VehicleType,
    onSelect: (VehicleType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tipo Vehiculo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VehicleType.entries.forEach { type ->
                FilterChip(
                    selected = selected == type,
                    onClick  = { onSelect(type) },
                    label    = { Text(type.label) },
                    colors   = FilterChipDefaults.filterChipColors(
                        containerColor          = MaterialTheme.colorScheme.surface,
                        labelColor              = MaterialTheme.colorScheme.primary,
                        selectedContainerColor  = MaterialTheme.colorScheme.primary,
                        selectedLabelColor      = MaterialTheme.colorScheme.onPrimary,
                    ),
                    border   = FilterChipDefaults.filterChipBorder(
                        enabled              = true,
                        selected             = selected == type,
                        borderColor          = MaterialTheme.colorScheme.primary,
                        selectedBorderColor  = MaterialTheme.colorScheme.primary,
                        borderWidth          = 1.dp,
                        selectedBorderWidth  = 1.dp,
                    ),
                )
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidationResult
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LimeAccent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivityBottomSheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, String) -> MinutesValidationResult,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(ActivityType.WALKING) }
    var minutesInput by remember { mutableStateOf("") }
    var errorMessageRes by remember { mutableStateOf<Int?>(null) }
    var isSaved by remember { mutableStateOf(false) }

    fun attemptSave() {
        if (isSaved) return
        when (val result = onSave(selectedType, minutesInput)) {
            is MinutesValidationResult.Valid -> {
                isSaved = true
                errorMessageRes = null
                onDismiss()
            }
            MinutesValidationResult.Empty -> {
                errorMessageRes = R.string.error_minutes_empty
            }
            MinutesValidationResult.NotWholeNumber -> {
                errorMessageRes = R.string.error_minutes_whole
            }
            MinutesValidationResult.OutOfRange -> {
                errorMessageRes = R.string.error_minutes_range
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CampusSurface,
        contentColor = DeepGreen,
        modifier = Modifier.testTag("log_activity_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Text(
                text = stringResource(R.string.log_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = DeepGreen,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.log_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenSecondary,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.activity_type_label),
                style = MaterialTheme.typography.titleSmall,
                color = DeepGreen,
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ActivityType.entries.forEach { type ->
                    val isSelected = selectedType == type
                    Surface(
                        onClick = { selectedType = type },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) LimeAccent else CampusSurface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) DeepGreen else CampusBorder,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .semantics {
                                role = Role.RadioButton
                                selected = isSelected
                            }
                            .testTag("activity_chip_${type.storageKey}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = type.icon(),
                                contentDescription = null,
                                tint = DeepGreen,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(type.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepGreen,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = minutesInput,
                onValueChange = { next ->
                    minutesInput = next
                    if (errorMessageRes != null) errorMessageRes = null
                },
                label = { Text(stringResource(R.string.minutes_field_label)) },
                placeholder = { Text(stringResource(R.string.minutes_field_placeholder)) },
                suffix = {
                    Text(
                        text = stringResource(R.string.minutes_suffix),
                        color = DeepGreenMuted,
                    )
                },
                singleLine = true,
                isError = errorMessageRes != null,
                supportingText = errorMessageRes?.let { resId ->
                    {
                        Text(
                            text = stringResource(resId),
                            color = ErrorRed,
                            modifier = Modifier.testTag("minutes_error_text"),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { attemptSave() },
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepGreen,
                    unfocusedBorderColor = CampusBorder,
                    focusedLabelColor = DeepGreen,
                    cursorColor = DeepGreen,
                    errorBorderColor = ErrorRed,
                    errorLabelColor = ErrorRed,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("minutes_input"),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { attemptSave() },
                enabled = !isSaved,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreen,
                    contentColor = CampusSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_activity_button"),
            ) {
                Text(
                    text = stringResource(R.string.save_activity_button),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

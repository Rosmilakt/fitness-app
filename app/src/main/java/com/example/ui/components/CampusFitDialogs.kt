package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MinutesValidationResult
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.ErrorRed

@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (String) -> MinutesValidationResult,
) {
    var input by remember(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    fun attemptSave() {
        when (onSave(input)) {
            is MinutesValidationResult.Valid -> {
                errorRes = null
                onDismiss()
            }
            MinutesValidationResult.Empty -> errorRes = R.string.error_goal_empty
            MinutesValidationResult.NotWholeNumber -> errorRes = R.string.error_goal_whole
            MinutesValidationResult.OutOfRange -> errorRes = R.string.error_goal_range
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        title = {
            Text(
                text = stringResource(R.string.edit_goal_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepGreen,
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.edit_goal_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepGreenSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        if (errorRes != null) errorRes = null
                    },
                    label = { Text(stringResource(R.string.edit_goal_field_label)) },
                    singleLine = true,
                    isError = errorRes != null,
                    supportingText = errorRes?.let { id ->
                        {
                            Text(
                                text = stringResource(id),
                                color = ErrorRed,
                                modifier = Modifier.testTag("goal_error_text"),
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
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { attemptSave() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreen,
                    contentColor = CampusSurface,
                ),
                modifier = Modifier.testTag("save_goal_button"),
            ) {
                Text(stringResource(R.string.save_goal_button))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_goal_button"),
            ) {
                Text(stringResource(R.string.action_cancel), color = DeepGreenSecondary)
            }
        },
    )
}

@Composable
fun ConfirmClearAllDialog(
    onDismiss: () -> Unit,
    onConfirmClear: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        title = {
            Text(
                text = stringResource(R.string.clear_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepGreen,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_dialog_message),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmClear()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = CampusSurface,
                ),
                modifier = Modifier.testTag("confirm_clear_all_button"),
            ) {
                Text(stringResource(R.string.action_confirm_clear))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_clear_all_button"),
            ) {
                Text(stringResource(R.string.action_cancel), color = DeepGreenSecondary)
            }
        },
    )
}

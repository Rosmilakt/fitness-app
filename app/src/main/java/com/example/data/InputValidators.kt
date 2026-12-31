package com.example.data

sealed interface MinutesValidationResult {
    data class Valid(val value: Int) : MinutesValidationResult
    data object Empty : MinutesValidationResult
    data object NotWholeNumber : MinutesValidationResult
    data object OutOfRange : MinutesValidationResult
}

private val WholeNumberRegex = Regex("^\\d+$")

/**
 * Validates that a user-entered string represents a whole number of minutes in [1, 1440].
 */
fun validateWholeMinutes(raw: String): MinutesValidationResult {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return MinutesValidationResult.Empty
    if (!WholeNumberRegex.matches(trimmed)) {
        return MinutesValidationResult.NotWholeNumber
    }
    val parsed = trimmed.toIntOrNull() ?: return MinutesValidationResult.OutOfRange
    return if (parsed in MIN_MINUTES..MAX_MINUTES) {
        MinutesValidationResult.Valid(parsed)
    } else {
        MinutesValidationResult.OutOfRange
    }
}

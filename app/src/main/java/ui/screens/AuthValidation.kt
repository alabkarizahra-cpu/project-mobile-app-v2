package ui.screens

internal fun authEmailValid(email: String): Boolean =
    Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())

internal fun authEmailSuggestion(email: String): String? {
    val value = email.trim()
    return when {
        value.endsWith("@hotmail.co", ignoreCase = true) -> value + "m"
        value.endsWith("@gmail.co", ignoreCase = true) -> value + "m"
        value.endsWith("@outlook.co", ignoreCase = true) -> value + "m"
        else -> null
    }
}

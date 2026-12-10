package ui.screens

import androidx.lifecycle.ViewModel
import data.ProfileRepository

class ProfileViewModel : ViewModel() {
    private val repository = ProfileRepository()

    val profileName: String = repository.getDisplayName()
        ?.takeIf { it.isNotBlank() }
        ?: "Guest"
}

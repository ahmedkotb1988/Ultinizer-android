package com.ultinizer.app.domain.validator

object AuthValidator {

    fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Email is required"
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Please enter a valid email"
        }
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isBlank()) return "Password is required"
        if (password.length < 8) return "Password must be at least 8 characters"
        return null
    }

    fun validateDisplayName(name: String): String? {
        if (name.isBlank()) return "Display name is required"
        if (name.length > 50) return "Display name must be 50 characters or fewer"
        return null
    }

    fun validateRoleLabel(label: String?): String? {
        if (label != null && label.length > 30) return "Role label must be 30 characters or fewer"
        return null
    }

    fun validateHouseholdName(name: String): String? {
        if (name.isBlank()) return "Household name is required"
        if (name.length > 100) return "Household name must be 100 characters or fewer"
        return null
    }

    fun validateInviteCode(code: String): String? {
        if (code.isBlank()) return "Invite code is required"
        return null
    }

    fun validateTaskTitle(title: String): String? {
        if (title.isBlank()) return "Title is required"
        if (title.length > 200) return "Title must be 200 characters or fewer"
        return null
    }
}

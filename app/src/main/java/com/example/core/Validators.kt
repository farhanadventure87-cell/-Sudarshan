package com.example.core

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE_REGEX = Regex("^\\+?[0-9\\s-]{8,16}$")

    fun validateName(name: String): ValidationResult {
        val trimmed = name.trim()
        return when {
            trimmed.length < 2 -> ValidationResult.Invalid("Enter at least 2 characters for your name.")
            trimmed.length > 60 -> ValidationResult.Invalid("Name must be 60 characters or fewer.")
            else -> ValidationResult.Valid
        }
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult.Invalid("Email address is required.")
            !EMAIL_REGEX.matches(trimmed) -> ValidationResult.Invalid("Enter a valid email address.")
            else -> ValidationResult.Valid
        }
    }

    fun validatePhone(phone: String): ValidationResult {
        val trimmed = phone.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult.Invalid("Phone number is required.")
            !PHONE_REGEX.matches(trimmed) -> ValidationResult.Invalid("Enter a valid phone number (8–16 digits).")
            else -> ValidationResult.Valid
        }
    }

    fun validatePassword(password: String): ValidationResult {
        return when {
            password.length < AppConstants.MIN_PASSWORD_LENGTH ->
                ValidationResult.Invalid("Password must be at least ${AppConstants.MIN_PASSWORD_LENGTH} characters.")
            password.none { it.isDigit() } ->
                ValidationResult.Invalid("Include at least one number in your password.")
            password.none { it.isLetter() } ->
                ValidationResult.Invalid("Include at least one letter in your password.")
            else -> ValidationResult.Valid
        }
    }

    fun validateOrderQuantity(rawQty: String): Pair<Int?, String?> {
        val qty = rawQty.trim().toIntOrNull()
        return when {
            qty == null || qty <= 0 -> null to "Enter a whole quantity of 1 or more."
            qty > AppConstants.MAX_ORDER_QUANTITY ->
                null to "Simulated order cap is ${AppConstants.MAX_ORDER_QUANTITY} shares per trade."
            else -> qty to null
        }
    }

    fun validateLimitPrice(rawPrice: String): Pair<Double?, String?> {
        val price = rawPrice.trim().toDoubleOrNull()
        return when {
            price == null || !price.isFinite() || price <= 0.0 ->
                null to "Enter a valid positive limit price."
            price > 1_000_000.0 -> null to "Limit price exceeds allowed paper-trading range."
            else -> price to null
        }
    }
}

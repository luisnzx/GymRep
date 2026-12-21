package com.example.gymtracker.data

enum class ProfileFieldError {
    SEX_INVALID,
    WEIGHT_RANGE,
    HEIGHT_RANGE,
    AGE_RANGE,
    CONSENT_REQUIRED
}

data class ProfileValidation(val errors: List<ProfileFieldError>) {
    val isValid: Boolean get() = errors.isEmpty()
}

/**
 * Pure validation for the onboarding/Profile questionnaire.
 *
 * Sex, weight, height and age are optional individually, but consent is
 * required as soon as any health field is filled in. Ages below 16 are
 * rejected because the app is 16+.
 */
object OnboardingValidation {
    const val MIN_WEIGHT = 30.0
    const val MAX_WEIGHT = 300.0
    const val MIN_HEIGHT = 120
    const val MAX_HEIGHT = 230
    const val MIN_AGE = 16
    const val MAX_AGE = 120

    private val SEX_VALUES = setOf("male", "female", "other")

    fun validate(
        sex: String,
        weight: String,
        height: String,
        age: String,
        acceptHealth: Boolean
    ): ProfileValidation {
        val errors = mutableListOf<ProfileFieldError>()

        if (sex.isNotBlank() && sex !in SEX_VALUES) errors += ProfileFieldError.SEX_INVALID

        val parsedWeight = weight.toDoubleOrNull()
        if (weight.isNotBlank() && (parsedWeight == null || parsedWeight < MIN_WEIGHT || parsedWeight > MAX_WEIGHT)) {
            errors += ProfileFieldError.WEIGHT_RANGE
        }

        val parsedHeight = height.toIntOrNull()
        if (height.isNotBlank() && (parsedHeight == null || parsedHeight < MIN_HEIGHT || parsedHeight > MAX_HEIGHT)) {
            errors += ProfileFieldError.HEIGHT_RANGE
        }

        val parsedAge = age.toIntOrNull()
        if (age.isNotBlank() && (parsedAge == null || parsedAge < MIN_AGE || parsedAge > MAX_AGE)) {
            errors += ProfileFieldError.AGE_RANGE
        }

        val touched = sex.isNotBlank() || weight.isNotBlank() || height.isNotBlank() || age.isNotBlank()
        if (touched && !acceptHealth) errors += ProfileFieldError.CONSENT_REQUIRED

        return ProfileValidation(errors)
    }

    /** Sex accepted by the muscle map; anything else means "no selection". */
    fun sexForMap(profileSex: String?): String? = when (profileSex) {
        "male" -> "male"
        "female" -> "female"
        else -> null
    }
}
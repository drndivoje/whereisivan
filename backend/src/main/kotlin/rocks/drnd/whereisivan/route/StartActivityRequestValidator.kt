package rocks.drnd.whereisivan.route

import io.github.drndivoje.vluent.api.Rules
import io.github.drndivoje.vluent.api.ValidationResult
import io.github.drndivoje.vluent.api.Validator
import io.github.drndivoje.vluent.api.Vluent

class StartActivityRequestValidator : Validator<StartActivityRequest> {
    val rules: Validator<StartActivityRequest> = Vluent.validator(StartActivityRequest::class.java)
        .field("startTime", StartActivityRequest::startTime, Rules.positive())
        .field(
            "startTime",
            StartActivityRequest::startTime,
            Rules.max(System.currentTimeMillis()).withMessage("Start time cannot be in the future")
        )
        .build()

    override fun validate(input: StartActivityRequest): ValidationResult {
        return rules.validate(input)
    }
}
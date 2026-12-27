package rocks.drnd.whereisivan.service

import io.github.drndivoje.vluent.api.Rules.between
import io.github.drndivoje.vluent.api.Rules.positive
import io.github.drndivoje.vluent.api.ValidationResult
import io.github.drndivoje.vluent.api.Validator
import io.github.drndivoje.vluent.api.Vluent
import rocks.drnd.whereisivan.route.LocationTrackingRequest


val locationTrackingRequestValidator: Validator<LocationTrackingRequest> =
    Vluent.validator(LocationTrackingRequest::class.java)
        .field("timestamp", LocationTrackingRequest::timeStamp, positive<Long>().and { it ->
            if (it > System.currentTimeMillis()) {
                ValidationResult.invalid("Timestamp cannot be in future")
            } else {
                ValidationResult.valid()
            }
        })
        .field("latitude", LocationTrackingRequest::latitude, between(-90.0, 90.0))
        .field("longitude", LocationTrackingRequest::longitude, between(-180.0, 180.0))
        .build()

fun validate(input: List<LocationTrackingRequest>): ValidationResult {
    val toList = input.flatMap { locationTrackingRequest ->
        val result = locationTrackingRequestValidator.validate(locationTrackingRequest)
        result.errors
    }.toList();
    return ValidationResult.of(toList);
}
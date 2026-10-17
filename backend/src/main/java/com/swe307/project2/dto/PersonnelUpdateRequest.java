
package com.swe307.project2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PersonnelUpdateRequest(
        @NotNull @Min(0) Integer salary,
        @Min(0) Integer commission
) {
}

package com.stayscape.property.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PropertyRequest(
        @NotNull Long hostId,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 255) String address,
        @NotNull @Positive BigDecimal pricePerNight,
        @NotNull @Min(1) Integer maxGuests
) {}

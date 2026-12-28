package com.stayscape.property.dto;

import com.stayscape.property.entity.PropertyStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PropertyResponse(
        Long id,
        Long hostId,
        String title,
        String city,
        String address,
        BigDecimal pricePerNight,
        Integer maxGuests,
        PropertyStatus status,
        Instant createdAt,
        Instant updatedAt
) {}

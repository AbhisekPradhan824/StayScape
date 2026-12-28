package com.stayscape.property.dto;

import org.springframework.stereotype.Component;

import com.stayscape.property.entity.Property;

@Component
public class PropertyMapper {

    public Property toEntity(PropertyRequest request) {
        Property property = new Property();
        applyRequest(property, request);
        return property;
    }

    public void applyRequest(Property property, PropertyRequest request) {
        property.setHostId(request.hostId());
        property.setTitle(request.title().trim());
        property.setCity(request.city().trim());
        property.setAddress(request.address().trim());
        property.setPricePerNight(request.pricePerNight());
        property.setMaxGuests(request.maxGuests());
    }

    public PropertyResponse toResponse(Property property) {
        return new PropertyResponse(
                property.getId(),
                property.getHostId(),
                property.getTitle(),
                property.getCity(),
                property.getAddress(),
                property.getPricePerNight(),
                property.getMaxGuests(),
                property.getStatus(),
                property.getCreatedAt(),
                property.getUpdatedAt()
        );
    }
}

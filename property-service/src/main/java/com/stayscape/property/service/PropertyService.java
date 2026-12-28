package com.stayscape.property.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.stayscape.property.dto.PropertyRequest;
import com.stayscape.property.dto.PropertyResponse;

public interface PropertyService {
	PropertyResponse create(PropertyRequest request);
	
	PropertyResponse getById(Long id);
	
	Page<PropertyResponse> search(String city, Pageable pageable);
	
	PropertyResponse update(Long id, PropertyRequest request);
	
	void delete(Long id);
}

package com.stayscape.property.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.stayscape.property.entity.Property;
import com.stayscape.property.entity.PropertyStatus;

public interface PropertyRepository extends JpaRepository<Property, Long> {
	Page<Property> findByStatus(PropertyStatus status, Pageable pageable);
	
	Page<Property> findByCityIgnoreCaseAndStatus(String city, PropertyStatus status, Pageable pageable);
}

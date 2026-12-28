package com.stayscape.property.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stayscape.property.dto.PropertyMapper;
import com.stayscape.property.dto.PropertyRequest;
import com.stayscape.property.dto.PropertyResponse;
import com.stayscape.property.entity.Property;
import com.stayscape.property.entity.PropertyStatus;
import com.stayscape.property.exception.PropertyNotFoundException;
import com.stayscape.property.repository.PropertyRepository;



@Service
@Transactional(readOnly=true)
public class PropertyServiceImpl implements PropertyService {
	
	private final PropertyRepository repo;
	private final PropertyMapper mapper;

	PropertyServiceImpl(PropertyRepository repo, PropertyMapper mapper) {
		this.repo = repo;
		this.mapper = mapper;
	}

	@Override
	@Transactional
	public PropertyResponse create(PropertyRequest request) {
		Property saved = repo.save(mapper.toEntity(request));
		return mapper.toResponse(saved);
	}

	@Override
	public PropertyResponse getById(Long id) {
		Property property = repo.findById(id).orElseThrow(()->new PropertyNotFoundException(id));
		return mapper.toResponse(property);
	}

	@Override
	public Page<PropertyResponse> search(String city, Pageable pageable) {
		Page<Property> page = (city==null || city.isBlank())?repo.findByStatus(PropertyStatus.ACTIVE, pageable):repo.findByCityIgnoreCaseAndStatus(city, PropertyStatus.ACTIVE, pageable);
		
		return page.map(mapper::toResponse);
	}

	@Override
	@Transactional
	public PropertyResponse update(Long id, PropertyRequest request) {
		Property property = repo.findById(id).orElseThrow(()-> new PropertyNotFoundException(id));
		mapper.applyRequest(property, request);
		return mapper.toResponse(repo.save(property));
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if(!repo.existsById(id)) {
			throw new PropertyNotFoundException(id);
		}
		repo.deleteById(id);

	}

}

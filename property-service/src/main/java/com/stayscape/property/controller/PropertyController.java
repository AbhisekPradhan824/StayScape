package com.stayscape.property.controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stayscape.property.dto.PropertyRequest;
import com.stayscape.property.dto.PropertyResponse;
import com.stayscape.property.service.PropertyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/properties")
public class PropertyController {
	@Autowired
	private PropertyService service;
	
	
	@PostMapping
	public ResponseEntity<PropertyResponse> create(@Valid @RequestBody PropertyRequest request){
		PropertyResponse created = service.create(request);
		
		return ResponseEntity.created(URI.create("/api/v1/properties/"+created.id())).body(created);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<PropertyResponse> getById(@PathVariable Long id){
		PropertyResponse response = service.getById(id);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping
    public ResponseEntity<Page<PropertyResponse>> search(
            @RequestParam(required = false) String city,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable
    ) {
        return ResponseEntity.ok(service.search(city, pageable));
    }
	
	
	@PutMapping("/{id}")
	public ResponseEntity<PropertyResponse> update(@PathVariable Long id, @Valid @RequestBody PropertyRequest request){
		PropertyResponse response = service.update(id, request);
		
		return ResponseEntity.ok(response);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id){
		service.delete(id);
		
		return ResponseEntity.noContent().build();
	}
}

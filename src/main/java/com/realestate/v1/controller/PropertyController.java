package com.realestate.v1.controller;

import com.realestate.v1.dto.PropertyDto;
import com.realestate.v1.service.PropertyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/properties")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropertyDto create(@RequestBody PropertyDto dto) {
        return propertyService.createProperty(dto);
    }

    @GetMapping
    public List<PropertyDto> getAll() {
        return propertyService.getAllProperties();
    }

    @GetMapping("/{id}")
    public PropertyDto getOne(@PathVariable Long id) {
        return propertyService.getProperty(id);
    }

    @PutMapping("/{id}")
    public PropertyDto update(@PathVariable Long id, @RequestBody PropertyDto dto) {
        return propertyService.updateProperty(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        propertyService.deleteProperty(id);
    }

    @PostMapping("/{id}/sync")
    public PropertyDto sync(@PathVariable Long id) {
        return propertyService.syncToOnOffice(id);
    }
}

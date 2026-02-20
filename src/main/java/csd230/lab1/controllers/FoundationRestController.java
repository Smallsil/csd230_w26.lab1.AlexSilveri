package csd230.lab1.controllers;

import csd230.lab1.entities.FoundationEntity;
import csd230.lab1.repositories.FoundationEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Foundation REST API", description = "JSON API for managing foundations")
@RestController
@RequestMapping("/api/rest/foundations")
@CrossOrigin(origins = "*")
public class FoundationRestController {

    private final FoundationEntityRepository foundationRepository;

    public FoundationRestController(FoundationEntityRepository foundationRepository) {
        this.foundationRepository = foundationRepository;
    }

    @Operation(summary = "Get all foundations as JSON")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<FoundationEntity> all() {
        return foundationRepository.findAll();
    }

    @Operation(summary = "Get a single foundation by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved foundation"),
            @ApiResponse(responseCode = "404", description = "Foundation not found")
    })
    @GetMapping("/{id}")
    public FoundationEntity getFoundation(@PathVariable Long id) {
        return foundationRepository.findById(id)
                .orElseThrow(() -> new FoundationNotFoundException(id));
    }

    @Operation(summary = "Create a new foundation")
    @ApiResponse(responseCode = "200", description = "Successfully created foundation")
    @PostMapping
    public FoundationEntity newFoundation(@RequestBody FoundationEntity newFoundation) {
        return foundationRepository.save(newFoundation);
    }

    @Operation(summary = "Update or Replace a foundation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated foundation"),
            @ApiResponse(responseCode = "404", description = "Foundation not found")
    })
    @PutMapping("/{id}")
    public FoundationEntity replaceFoundation(@RequestBody FoundationEntity newFoundation, @PathVariable Long id) {
        return foundationRepository.findById(id)
                .map(foundation -> {
                    foundation.setSkinType(newFoundation.getSkinType());
                    foundation.setCoverageLevel(newFoundation.getCoverageLevel());
                    foundation.setPrice(newFoundation.getPrice());
                    return foundationRepository.save(foundation);
                })
                .orElseGet(() -> {
                    newFoundation.setId(id);
                    return foundationRepository.save(newFoundation);
                });
    }

    @Operation(summary = "Delete a foundation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted foundation"),
            @ApiResponse(responseCode = "404", description = "Foundation not found")
    })
    @DeleteMapping("/{id}")
    public void deleteFoundation(@PathVariable Long id) {
        if (!foundationRepository.existsById(id)) {
            throw new FoundationNotFoundException(id);
        }
        foundationRepository.deleteById(id);
    }
}
package csd230.lab1.controllers;

import csd230.lab1.entities.LipstickEntity;
import csd230.lab1.repositories.LipstickEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Lipstick REST API", description = "JSON API for managing lipsticks")
@RestController
@RequestMapping("/api/rest/lipsticks")
@CrossOrigin(origins = "*")
public class LipstickRestController {

    private final LipstickEntityRepository lipstickRepository;

    public LipstickRestController(LipstickEntityRepository lipstickRepository) {
        this.lipstickRepository = lipstickRepository;
    }

    @Operation(summary = "Get all lipsticks as JSON")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<LipstickEntity> all() {
        return lipstickRepository.findAll();
    }

    @Operation(summary = "Get a single lipstick by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved lipstick"),
            @ApiResponse(responseCode = "404", description = "Lipstick not found")
    })
    @GetMapping("/{id}")
    public LipstickEntity getLipstick(@PathVariable Long id) {
        return lipstickRepository.findById(id)
                .orElseThrow(() -> new LipstickNotFoundException(id));
    }

    @Operation(summary = "Create a new lipstick")
    @ApiResponse(responseCode = "200", description = "Successfully created lipstick")
    @PostMapping
    public LipstickEntity newLipstick(@RequestBody LipstickEntity newLipstick) {
        return lipstickRepository.save(newLipstick);
    }

    @Operation(summary = "Update or Replace a lipstick")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated lipstick"),
            @ApiResponse(responseCode = "404", description = "Lipstick not found")
    })
    @PutMapping("/{id}")
    public LipstickEntity replaceLipstick(@RequestBody LipstickEntity newLipstick, @PathVariable Long id) {
        return lipstickRepository.findById(id)
                .map(lipstick -> {
                    lipstick.setSkinType(newLipstick.getSkinType());
                    lipstick.setFinishType(newLipstick.getFinishType());
                    lipstick.setPrice(newLipstick.getPrice());
                    return lipstickRepository.save(lipstick);
                })
                .orElseGet(() -> {
                    newLipstick.setId(id);
                    return lipstickRepository.save(newLipstick);
                });
    }

    @Operation(summary = "Delete a lipstick")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted lipstick"),
            @ApiResponse(responseCode = "404", description = "Lipstick not found")
    })
    @DeleteMapping("/{id}")
    public void deleteLipstick(@PathVariable Long id) {
        if (!lipstickRepository.existsById(id)) {
            throw new LipstickNotFoundException(id);
        }
        lipstickRepository.deleteById(id);
    }
}
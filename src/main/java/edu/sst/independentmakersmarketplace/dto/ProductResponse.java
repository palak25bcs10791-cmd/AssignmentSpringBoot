package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record ProductResponse(
        Long id, String name, String description, Set<String> tags, Long sellerId) {
}

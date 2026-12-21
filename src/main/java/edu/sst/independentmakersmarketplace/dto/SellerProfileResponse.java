package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record SellerProfileResponse(
        Long id, String shopName, String email, String description, Set<String> categories) {
}

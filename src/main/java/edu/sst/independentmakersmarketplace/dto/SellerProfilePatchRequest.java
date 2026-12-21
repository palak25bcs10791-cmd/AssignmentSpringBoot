package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record SellerProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 255) String shopName,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Email @Size(max = 255) String email,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 2000) String description,
        @Size(min = 1) Set<@NotBlank @Size(max = 255) String> categories) {
}

package com.gorent.gorent.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * An address — city and street, Saudi Arabia only (SRS §3.1.1.1; contract §7.2).
 *
 * <p>Used in requests and responses wherever the contract has an {@code address} object,
 * e.g. {@code {"city": "Riyadh", "street": "King Fahd Rd"}}.</p>
 *
 * <p>Both fields are required (validated when the address is part of a request).
 * "Saudi Arabia only" is not checked here — it needs server logic (task #51).</p>
 */
public record AddressDto(

        @NotBlank(message = "City is required.")
        String city,

        @NotBlank(message = "Street is required.")
        String street) {
}

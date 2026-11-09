package com.gorent.gorent.dto;

/**
 * An address — city and street, Saudi Arabia only (SRS §3.1.1.1; contract §7.2).
 *
 * <p>Used in requests and responses wherever the contract has an {@code address} object,
 * e.g. {@code {"city": "Riyadh", "street": "King Fahd Rd"}}.</p>
 *
 * <p>Validation rules (both fields required; Saudi Arabia only) are added in a later step.</p>
 */
public record AddressDto(String city, String street) {
}

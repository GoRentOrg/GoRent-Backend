package com.gorent.gorent.entity;

import java.math.BigDecimal;

public record VehicleAttributeDetails(
    Long id,
    Long vehicleId,
    String name,
    // if valueText is set, then it is a text value
    String valueText,
    // if valueNumber is set, then it is a numerical value
    BigDecimal valueNumber,
    String unit
) {

}

package com.gorent.gorent.entity;

import java.time.LocalDate;

/** Why a vehicle is not rentable, as the owner entered it. */
public record UnavailableInfo(String reason, LocalDate whenStarted, LocalDate whenEnd) {
}

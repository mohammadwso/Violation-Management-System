package com.example.violationmanagementsystem.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Helpers for vehicle ids in the form {@code <regionCode>-<source>-<number>},
 * for example {@code SA-04-VIM-0035}, where the region code is {@code SA-04}.
 */
public final class VehicleIdUtils {

    // group 1 = region code (e.g. SA-04), then source (letters), then the vehicle number (digits)
    private static final Pattern VEHICLE_ID = Pattern.compile("^([A-Z]{2}-\\d{2})-[A-Z]+-\\d+$");

    private VehicleIdUtils() {
        // utility class: no instances
    }

    /**
     * Returns the region code part of a vehicle id, e.g. {@code SA-04} for {@code SA-04-VIM-0035}.
     *
     * @throws IllegalArgumentException if the vehicle id is null or not in the expected format
     */
    public static String extractRegionCode(String vehicleId) {
        if (vehicleId == null) {
            throw new IllegalArgumentException("vehicleId is null");
        }
        Matcher matcher = VEHICLE_ID.matcher(vehicleId.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("vehicleId has an invalid format: " + vehicleId);
        }
        return matcher.group(1);
    }
}

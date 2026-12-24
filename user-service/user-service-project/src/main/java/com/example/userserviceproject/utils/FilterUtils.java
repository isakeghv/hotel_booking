package com.example.userserviceproject.utils;

/**
 * Helpers for the optional filters of a search.
 */
public final class FilterUtils {

    private FilterUtils(){}

    /**
     * Treats an empty or blank filter as not given.
     *
     * @param value the filter as sent, or null
     * @return the trimmed value, or null if it is null or blank
     */
    public static String blankToNull(String value){
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}

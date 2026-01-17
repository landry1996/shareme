package net.landry.sharemebackend.share.helpers;


import lombok.AllArgsConstructor;

import java.util.Map;

@AllArgsConstructor
public class VisibilityHelper {
    private final Map<String, Boolean> visibilityMap;

    public boolean isVisible(String field) {
        return visibilityMap.getOrDefault(field, true);
    }

    public String getIfVisible(String field, String value) {
        return isVisible(field) ? value : null;
    }
}
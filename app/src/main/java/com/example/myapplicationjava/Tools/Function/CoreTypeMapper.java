package com.example.myapplicationjava.Tools.Function;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class CoreTypeMapper {

    private static final Map<String, String> CORE_TYPE_DISPLAY_NAMES;

    static {
        HashMap<String, String> typeMap = new HashMap<>();
        typeMap.put("2-1A", "淤泥(2-1A)");
        typeMap.put("2-1B", "淤泥质土(2-1B)");
        typeMap.put("3-1", "粉细砂(3-1)");
        typeMap.put("3-2", "中粗砂(3-2)");
        typeMap.put("3-3", "砾砂(3-3)");
        typeMap.put("4-2B", "淤泥质土(4-2B)");
        typeMap.put("4N-2", "可塑状黏性土(4N-2)");
        typeMap.put("4N-3", "硬塑-坚硬状黏性土(4N-3)");
        typeMap.put("5C-2", "硬塑-坚硬状黏性土(含红黏土）(5C-2)");
        typeMap.put("5H-2", "硬塑-坚硬状（砂质、砾质）黏性土(5H-2)");
        typeMap.put("5Z-2", "硬塑-坚硬状（砂质、砾质）黏性土(5Z-2)");
        typeMap.put("6H", "岩浆岩全风化(6H)");
        typeMap.put("6Z", "变质岩全风化(6Z)");
        typeMap.put("7-3", "粉砂岩、细砂岩、泥质粉砂岩强风化(7-3)");
        typeMap.put("7C", "石灰岩强风化(7C)");
        typeMap.put("7H-A", "半岩半土状强风化(7H-A)");
        typeMap.put("7Z-A", "半岩半土状强风化(7Z-A)");
        typeMap.put("7Z-B", "碎块状强风化(7Z-B)");
        typeMap.put("8-1", "砾岩、粗砂岩、含砾粗砂岩中等风化(8-1)");
        typeMap.put("8C-1", "泥炭质灰岩、泥灰岩中等风化(8C-1)");
        typeMap.put("8H", "岩浆岩中等风化(8H)");
        typeMap.put("9-1", "砾岩、粗砂岩、含砾粗砂岩微风化(9-1)");
        typeMap.put("9-3", "粉砂岩、细砂岩、泥质粉砂岩微风化(9-3)");
        typeMap.put("9C-2", "石灰岩、硅质灰岩微风化(9C-2)");
        typeMap.put("9H", "岩浆岩微风化(9H)");
        typeMap.put("9Z", "变质岩微风化(9Z)");
        CORE_TYPE_DISPLAY_NAMES = Collections.unmodifiableMap(typeMap);
    }

    private CoreTypeMapper() {
    }

    public static String toDisplayName(String coreTypeCode) {
        if (coreTypeCode == null) {
            return "";
        }

        String normalizedCode = normalizeCode(coreTypeCode);
        if (normalizedCode.isEmpty()) {
            return "";
        }

        String displayName = CORE_TYPE_DISPLAY_NAMES.get(normalizedCode);
        return displayName == null ? coreTypeCode.trim() : displayName;
    }

    public static String normalizeCode(String coreTypeCode) {
        if (coreTypeCode == null) {
            return "";
        }
        return coreTypeCode.trim().toUpperCase(Locale.ROOT);
    }
}

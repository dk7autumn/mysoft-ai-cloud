package com.mysoft.ai.web.module.chat.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PermissionConfig {
    private static final HashMap<String, String> conditionsMap = new HashMap<>();

    static {
        conditionsMap.put("myBusinessUnit", "BUGUID in (SELECT BUGUID FROM myUserBusinessUnitMapping WHERE UserId = '#{uid}') ");
        conditionsMap.put("p_Project", "p_projectId in (SELECT ProjectId FROM myUserProjectMapping WHERE UserId  = '#{uid}')");
    }

    public static Map<String, String> getConditionsMap() {
        return Collections.unmodifiableMap(conditionsMap);
    }
}

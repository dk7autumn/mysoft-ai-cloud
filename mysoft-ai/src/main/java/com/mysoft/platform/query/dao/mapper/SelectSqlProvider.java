package com.mysoft.platform.query.dao.mapper;

import java.util.Map;

public class SelectSqlProvider {

    // 危险关键字集合（防止SQL注入）
    private static final String[] DANGEROUS_KEYWORDS = {
            "INSERT", "UPDATE", "DELETE", "TRUNCATE",
            "DROP", "ALTER", "CREATE",
            "EXEC", "EXECUTE", "CALL",
            "SCRIPT", "JAVASCRIPT", "VBSCRIPT", "EXPRESSION"
    };

    public String executeQuery(Map<String, Object> parameter) {
        String sql = (String) parameter.get("sql");
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL语句不能为空");
        }

        String trimSql = sql.trim();
        String upperSql = trimSql.toUpperCase();

        // 检查危险关键字
        for (String keyword : DANGEROUS_KEYWORDS) {
            if (upperSql.contains(keyword)) {
                throw new IllegalArgumentException("SQL语句包含危险关键字，已被阻止执行");
            }
        }

        return trimSql;
    }

}

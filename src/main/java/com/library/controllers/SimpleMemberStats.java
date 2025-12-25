// SimpleMemberStats.java
package main.java.com.library.controllers;

import main.java.com.library.utils.DatabaseManager;
import java.sql.*;

public class SimpleMemberStats {


    public String getSimpleStatistics() {
        StringBuilder stats = new StringBuilder();

        try (Connection conn = DatabaseManager.getConnection()) {

            // 1. Базовые счетчики
            stats.append("📊 СТАТИСТИКА ЧИТАТЕЛЕЙ\n");
            stats.append("══════════════════════════════\n\n");

            // Всего читателей
            stats.append(getTotalMembers(conn));
            stats.append("\n");

            // По типам
            stats.append(getMembersByType(conn));
            stats.append("\n");

            // Активность
            stats.append(getActivityStats(conn));
            stats.append("\n");

            // Простая "рекомендация"
            stats.append(getSimpleRecommendation(conn));

        } catch (SQLException e) {
            stats.append("Ошибка загрузки статистики");
            e.printStackTrace();
        }

        return stats.toString();
    }

    private String getTotalMembers(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM members";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int total = rs.getInt("total");
                return String.format("👥 ВСЕГО ЧИТАТЕЛЕЙ: %d человек\n", total);
            }
        }
        return "";
    }

    private String getMembersByType(Connection conn) throws SQLException {
        String sql = """
            SELECT 
                membership_type,
                COUNT(*) as count,
                ROUND(100.0 * COUNT(*) / (SELECT COUNT(*) FROM members), 1) as percent
            FROM members 
            GROUP BY membership_type 
            ORDER BY count DESC
            """;

        StringBuilder result = new StringBuilder("🎓 РАСПРЕДЕЛЕНИЕ ПО ТИПАМ:\n");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String type = rs.getString("membership_type");
                int count = rs.getInt("count");
                double percent = rs.getDouble("percent");

                // Простые символы для наглядности
                String icon = getIconForType(type);
                result.append(String.format("%s %s: %d (%.1f%%)\n",
                        icon, type, count, percent));
            }
        }

        return result.toString();
    }

    private String getActivityStats(Connection conn) throws SQLException {
        String sql = """
            SELECT 
                is_active,
                COUNT(*) as count
            FROM members 
            GROUP BY is_active
            """;

        StringBuilder result = new StringBuilder("✅ АКТИВНОСТЬ:\n");
        int active = 0, inactive = 0, total = 0;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                boolean isActive = rs.getBoolean("is_active");
                int count = rs.getInt("count");

                if (isActive) active = count;
                else inactive = count;

                total += count;
            }
        }

        double activePercent = total > 0 ? (100.0 * active / total) : 0;

        // Простая визуализация
        result.append(String.format("Активных: %d\n", active));
        result.append(String.format("Неактивных: %d\n", inactive));
        result.append(String.format("Процент активных: %.1f%%\n", activePercent));

        // Простая оценка
        if (activePercent > 80) {
            result.append("⭐ Отличный показатель!\n");
        } else if (activePercent > 60) {
            result.append("👍 Хорошо, можно лучше\n");
        } else {
            result.append("⚠️ Нужно привлекать читателей\n");
        }

        return result.toString();
    }

    private String getSimpleRecommendation(Connection conn) throws SQLException {
        // Какая группа самая активная?
        String sql = """
            SELECT 
                membership_type,
                ROUND(100.0 * SUM(CASE WHEN is_active THEN 1 ELSE 0 END) / COUNT(*), 1) as active_rate
            FROM members
            GROUP BY membership_type
            ORDER BY active_rate DESC
            LIMIT 1
            """;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String bestType = rs.getString("membership_type");
                double rate = rs.getDouble("active_rate");

                return String.format("\n💡 РЕКОМЕНДАЦИЯ:\n" +
                        "Самая активная группа: %s (%.1f%% активны)\n" +
                        "Делайте акцент на этой аудитории!", bestType, rate);
            }
        }

        return "\n💡 РЕКОМЕНДАЦИЯ:\nПродолжайте привлекать читателей!";
    }

    private String getIconForType(String type) {
        switch(type) {
            case "СТУДЕНТ": return "🎓";
            case "ПРЕПОДАВАТЕЛЬ": return "👨‍🏫";
            case "ВНЕШНИЙ": return "👤";
            default: return "👥";
        }
    }
}
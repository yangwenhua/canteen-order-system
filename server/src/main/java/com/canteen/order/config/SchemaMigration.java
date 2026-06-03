package com.canteen.order.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaMigration implements ApplicationRunner {
  private final JdbcTemplate jdbcTemplate;

  public SchemaMigration(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public void run(ApplicationArguments args) {
    addColumnIfMissing("categories", "creator", "VARCHAR(80) NOT NULL DEFAULT 'admin'");
    addColumnIfMissing("categories", "display_in_daily", "TINYINT(1) NOT NULL DEFAULT 1");
    addColumnIfMissing("categories", "created_at", "DATETIME DEFAULT CURRENT_TIMESTAMP");
    addColumnIfMissing("categories", "updated_at", "DATETIME NULL");
    addColumnIfMissing("menu_publications", "dish_ids", "TEXT NULL");
    addColumnIfMissing("menu_publications", "stock_json", "TEXT NULL");
  }

  private void addColumnIfMissing(String tableName, String columnName, String definition) {
    Integer count = jdbcTemplate.queryForObject("""
        SELECT COUNT(*) FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?
        """, Integer.class, tableName, columnName);
    if (count == null || count == 0) {
      jdbcTemplate.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + definition);
    }
  }
}

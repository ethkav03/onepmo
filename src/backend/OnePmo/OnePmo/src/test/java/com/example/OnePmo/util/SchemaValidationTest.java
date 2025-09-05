package com.example.OnePmo.util;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@ActiveProfiles("postgresTest")
public class SchemaValidationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Test
    void validateTaskTableExists() {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'task'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        assertNotNull(count, "Table existence query returned null");
        assertTrue(count > 0, "Task table does not exist in the database");
    }

    @Test
    void validateProjectTableExists() {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'project'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        assertNotNull(count, "Table existence query returned null");
        assertTrue(count > 0, "Project table does not exist in the database");
    }

    @Test
    void validateCompanyTableExists() {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'company'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        assertNotNull(count, "Table existence query returned null");
        assertTrue(count > 0, "Company table does not exist in the database");
    }
    @Test
    void validateDepartmentTableExists() {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'department'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        assertNotNull(count, "Table existence query returned null");
        assertTrue(count > 0, "Company table does not exist in the database");
    }
}


package com.example.OnePmo.cache;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.service.UserService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("postgresTest")
@AutoConfigureMockMvc
public class UserCacheTest {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        cacheManager.getCache("company-users").clear();
        dataLoader.clearCompanies();
    }

    @Test
    @Transactional
    public void testCacheEvictOnUpdate() throws AccessDeniedException {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);
        dataLoader.user2.setCompanyId(dataLoader.company1.getId());

        dataLoader.saveUsers();
        Long requestId = dataLoader.user1.getId();
        Long userId = dataLoader.user2.getId();
        Long companyId = dataLoader.company1.getId();

        List<String> departments = new ArrayList<>(Arrays.asList("HR", "SALES"));


        Cache companyUserCache = cacheManager.getCache("company-users");
        Cache projectUserCache = cacheManager.getCache("project-users");

        companyUserCache.put(companyId, dataLoader.company1);
        projectUserCache.put(companyId, dataLoader.company1);

        assertNotNull(companyUserCache, "Cache should not be null");
        assertNotNull(projectUserCache, "Cache should not be null");
        // Evict cache
        userService.updateDepartments(userId, departments, requestId);

        // Verify cache evicted
       assertNull(companyUserCache.get(companyId), "Cache should be evicted after delete");
       assertNull(projectUserCache.get(companyId), "Cache should be evicted after delete");
    }
}

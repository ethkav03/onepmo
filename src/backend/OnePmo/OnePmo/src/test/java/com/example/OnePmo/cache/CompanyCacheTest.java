package com.example.OnePmo.cache;

import com.example.OnePmo.dao.CompanyRepository;
import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.CompanyDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.service.CompanyService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("postgresTest")
@AutoConfigureMockMvc
public class CompanyCacheTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        cacheManager.getCache("company").clear();
        cacheManager.getCache("company-users").clear();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
    }


    @Test
    @Transactional
    void testSaveCompany() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();

        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        CompanyDto result = companyService.getCompany(id, requestId);

        assertNotNull(result);
        assertEquals(dataLoader.company1.getName(), result.getName());
        assertEquals(dataLoader.company1.getId(), result.getId());
    }

    @Test
    @Transactional
    public void testGetCompanyCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        CompanyDto firstCallResult = companyService.getCompany(companyId, requestId);
        Cache cache = cacheManager.getCache("company");
        CompanyDto cachedResult = cache.get(companyId, CompanyDto.class);

        assertNotNull(cachedResult, "Cache should contain the company");
        assertEquals(firstCallResult, cachedResult);

        CompanyDto secondCallResult = companyService.getCompany(companyId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testGetCompanyUsersCache() {

        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        List<UserDto> firstCallResult = companyService.getCompanyUsers(companyId, requestId);

        Cache cache = cacheManager.getCache("company-users");
        assertNotNull(cache, "Cache should not be null");

        Cache.ValueWrapper wrapper = cache.get(companyId);
        assertNotNull(wrapper, "Cache entry should not be null");
        List<UserDto> cachedResult = (List<UserDto>) wrapper.get();

        assertEquals(firstCallResult, cachedResult, "Cache should contain the correct value");

        List<UserDto> secondCallResult = companyService.getCompanyUsers(companyId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testCacheEvictOnDelete() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();

        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setOwnerId(requestId);
        dataLoader.saveCompanies();

        companyService.getCompany(companyId, requestId);
        companyService.getCompanyUsers(companyId, requestId);

        Cache userCache = cacheManager.getCache("company-users");
        Cache cache = cacheManager.getCache("company");

        assertNotNull(userCache, "Cache should not be null");
        assertNotNull(cache.get(companyId, CompanyDto.class), "Cache should contain the company");

        // Evict cache
        companyService.deleteCompany(companyId, requestId);

        // Verify cache evicted
        assertNull(cache.get(companyId, CompanyDto.class), "Cache should be evicted after delete");
        assertNull(userCache.get(companyId), "Cache should be evicted after delete");
    }

    @Test
    @Transactional
    public void TestCacheEvictOnUpdate() {

        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(new ArrayList<>(Collections.singleton(dataLoader.user1.getId())));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setOwnerId(requestId);
        dataLoader.saveCompanies();


        companyService.getCompany(companyId, requestId);
        companyService.getCompanyUsers(companyId, requestId);

        Cache cache = cacheManager.getCache("company");
        Cache userCache = cacheManager.getCache("company-users");

        assertNotNull(cache.get(companyId, CompanyDto.class), "Cache should contain the company");
        assertNotNull(userCache, "Cache should not be null");
        // Evict cache
        CompanyCommand companyCommand = new CompanyCommand("Updated name");
        companyService.updateCompany(dataLoader.company1.getId(), companyCommand, requestId);

        // Verify cache evicted
        assertNull(cache.get(companyId, CompanyDto.class), "Cache should be evicted after update");
        assertNotNull(userCache.get(companyId), "Cache shouldn't be evicted after update");
    }

    @Test
    @Transactional
    public void TestCacheEvictOnMembersUpdate() {

        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(new ArrayList<>(Arrays.asList(dataLoader.user1.getId(), dataLoader.user2.getId())));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        Long projectId = 20L;
        dataLoader.company1.setOwnerId(requestId);
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);
        dataLoader.saveUsers();

        List<Long> newMembers = new ArrayList<>(Arrays.asList(dataLoader.user1.getId(), dataLoader.user3.getId()));

        companyService.getCompany(companyId, requestId);
        companyService.getCompanyUsers(companyId, requestId);

        Cache cache = cacheManager.getCache("company");
        Cache userCache = cacheManager.getCache("company-users");
        Cache projectCache = cacheManager.getCache("project");
        Cache projectsCache = cacheManager.getCache("projects");
        Cache projectUserCache = cacheManager.getCache("project-users");

        projectsCache.put(companyId, Arrays.asList(dataLoader.company1));
        projectCache.put(projectId, dataLoader.company1);
        projectUserCache.put(projectId, dataLoader.company1);

        assertNotNull(cache.get(companyId, CompanyDto.class), "Cache should contain the company");
        assertNotNull(userCache, "Cache should not be null");
        assertNotNull(projectsCache, "Cache should not be null");
        assertNotNull(projectCache, "Cache should not be null");
        assertNotNull(projectUserCache.get(projectId), "Cache should contain the project");
        // Evict cache
        companyService.updateMembers(dataLoader.company1.getId(), newMembers, requestId);

        // Verify cache evicted
        assertNull(cache.get(companyId, CompanyDto.class), "Cache should be evicted after update");
        assertNull(userCache.get(companyId), "Cache should be evicted after update");

        assertNull(projectsCache.get(companyId), "Cache should be evicted after update");
        assertNull(projectCache.get(projectId), "Cache should be evicted after update");
        assertNull(projectUserCache.get(projectId), "Cache should be evicted after update");
    }
}

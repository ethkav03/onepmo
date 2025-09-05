package com.example.OnePmo.cache;

import com.example.OnePmo.dao.DepartmentRepository;
import com.example.OnePmo.model.command.DepartmentCommand;
import com.example.OnePmo.model.dto.DepartmentDto;
import com.example.OnePmo.service.DepartmentService;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("postgresTest")
@AutoConfigureMockMvc
public class DepartmentCacheTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadDepartments();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        cacheManager.getCache("department").clear();
        cacheManager.getCache("departments").clear();
        dataLoader.clearDepartments();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
    }


    @Test
    @Transactional
    void testSaveDepartment() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.departmentA1.setCompany(dataLoader.company1);
        dataLoader.departmentA2.setCompany(dataLoader.company1);
        dataLoader.saveDepartments();

        Long id = dataLoader.departmentA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        DepartmentDto result = departmentService.getDepartment(id, companyId, requestId);

        assertNotNull(result);
        assertEquals(dataLoader.departmentA1.getName(), result.getName());
    }

    @Test
    @Transactional
    public void testGetDepartmentCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.departmentA1.setCompany(dataLoader.company1);
        dataLoader.departmentA2.setCompany(dataLoader.company1);
        dataLoader.saveDepartments();

        Long departmentId = dataLoader.departmentA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        DepartmentDto firstCallResult = departmentService.getDepartment(departmentId, companyId, requestId);
        Cache cache = cacheManager.getCache("department");
        DepartmentDto cachedResult = cache.get(departmentId, DepartmentDto.class);

        assertNotNull(cachedResult, "Cache should contain the department");
        assertEquals(firstCallResult, cachedResult);

        DepartmentDto secondCallResult = departmentService.getDepartment(departmentId, companyId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testGetDepartmentsCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.departmentA1.setCompany(dataLoader.company1);
        dataLoader.departmentA2.setCompany(dataLoader.company1);
        dataLoader.saveDepartments();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        List<DepartmentDto> firstCallResult = departmentService.getAllDepartments(companyId,requestId);
        Cache cache = cacheManager.getCache("departments");
        assertNotNull(cache, "Cache should not be null");

        Cache.ValueWrapper wrapper = cache.get(companyId);
        assertNotNull(wrapper, "Cache entry should not be null");
        List<DepartmentDto> cachedResult = (List<DepartmentDto>) wrapper.get();

        assertNotNull(cachedResult, "Cache should contain the departments");
        assertEquals(firstCallResult, cachedResult);

        List<DepartmentDto> secondCallResult = departmentService.getAllDepartments(companyId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }
    @Test
    @Transactional
    public void testCreateDepartmentsCache() {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        DepartmentCommand departmentCommand = new DepartmentCommand(dataLoader.departmentA1.getName());
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        Cache companyCache = cacheManager.getCache("company");
        Cache departmentCache = cacheManager.getCache("departments");

        companyCache.put(companyId, dataLoader.company1);
        departmentCache.put(companyId, dataLoader.departmentA1);

        assertNotNull(departmentCache, "Cache should not be null");
        assertNotNull(companyCache, "Cache should not be null");

        departmentService.createDepartment(departmentCommand, companyId, requestId);

        assertNull(departmentCache.get(companyId), "Cache should be evicted after creation");
        assertNull(companyCache.get(companyId), "Cache should be evicted after creation");
    }

    @Test
    @Transactional
    public void testCacheEvictOnDelete() {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.departmentA1.setCompany(dataLoader.company1);
        dataLoader.departmentA2.setCompany(dataLoader.company1);
        dataLoader.saveDepartments();

        Long departmentId = dataLoader.departmentA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        departmentService.getDepartment(departmentId, companyId, requestId);
        departmentService.getAllDepartments(companyId, requestId);

        Cache companyCache = cacheManager.getCache("company");
        Cache companyUserCache = cacheManager.getCache("company-users");
        Cache departmentCache = cacheManager.getCache("department");
        Cache departmentsCache = cacheManager.getCache("departments");

        companyCache.put(companyId, dataLoader.company1);
        companyUserCache.put(companyId, dataLoader.company1);

        assertNotNull(companyUserCache, "Cache should not be null");
        assertNotNull(companyCache, "Cache should not be null");
        assertNotNull(departmentCache.get(departmentId, DepartmentDto.class), "Cache should contain the department");
        assertNotNull(departmentsCache.get(companyId), "Cache should contain the department");

        // Evict cache
        departmentService.deleteDepartment(departmentId, companyId, requestId);

        // Verify cache evicted
        assertNull(departmentCache.get(departmentId, DepartmentDto.class), "Cache should be evicted after delete");
        assertNull(departmentsCache.get(companyId), "Cache should be evicted after delete");
        assertNull(companyCache.get(companyId), "Cache should be evicted after delete");
        assertNull(companyUserCache.get(companyId), "Cache should be evicted after delete");
    }

    @Test
    @Transactional
    public void testCacheEvictOnUpdate() {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.departmentA1.setCompany(dataLoader.company1);
        dataLoader.departmentA2.setCompany(dataLoader.company1);
        dataLoader.saveDepartments();

        Long departmentId = dataLoader.departmentA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        departmentService.getDepartment(departmentId, companyId, requestId);
        departmentService.getAllDepartments(companyId, requestId);

        Cache companyCache = cacheManager.getCache("company");
        Cache companyUserCache = cacheManager.getCache("company-users");
        Cache departmentCache = cacheManager.getCache("department");
        Cache departmentsCache = cacheManager.getCache("departments");

        companyCache.put(companyId, dataLoader.company1);
        companyUserCache.put(companyId, dataLoader.company1);

        assertNotNull(companyUserCache, "Cache should not be null");
        assertNotNull(companyCache, "Cache should not be null");
        assertNotNull(departmentCache.get(departmentId, DepartmentDto.class), "Cache should contain the department");
        assertNotNull(departmentsCache.get(companyId), "Cache should contain the department");

        // Evict cache
        DepartmentCommand departmentCommand = DepartmentCommand.builder()
                .name("new name")
                .build();
        departmentService.updateDepartment(dataLoader.departmentA1.getId(), companyId, departmentCommand, requestId);

        // Verify cache evicted
        assertNull(departmentCache.get(departmentId, DepartmentDto.class), "Cache should be evicted after delete");
        assertNull(departmentsCache.get(companyId), "Cache should be evicted after delete");
        assertNull(companyCache.get(companyId), "Cache should be evicted after delete");
        assertNull(companyUserCache.get(companyId), "Cache should be evicted after delete");
    }
}

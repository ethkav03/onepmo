package com.example.OnePmo.cache;

import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.model.command.ProjectCommand;
import com.example.OnePmo.model.dto.ProjectDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.service.ProjectService;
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
public class ProjectCacheTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadProjects();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        cacheManager.getCache("project").clear();
        cacheManager.getCache("projects").clear();
        cacheManager.getCache("project-users").clear();
        dataLoader.clearProjects();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
    }


    @Test
    @Transactional
    void testSaveProject() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        Long id = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        ProjectDto result = projectService.getProject(id, requestId);

        assertNotNull(result);
        assertEquals(dataLoader.projectA1.getProjectName(), result.getProjectName());
    }

    @Test
    @Transactional
    public void testGetProjectCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        ProjectDto firstCallResult = projectService.getProject(projectId, requestId);
        Cache cache = cacheManager.getCache("project");
        ProjectDto cachedResult = cache.get(projectId, ProjectDto.class);

        assertNotNull(cachedResult, "Cache should contain the project");
        assertEquals(firstCallResult, cachedResult);

        ProjectDto secondCallResult = projectService.getProject(projectId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testGetProjectsCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        List<ProjectDto> firstCallResult = projectService.getAllProjects(companyId, requestId);
        Cache cache = cacheManager.getCache("projects");
        assertNotNull(cache, "Cache should not be null");

        Cache.ValueWrapper wrapper = cache.get(companyId);
        assertNotNull(wrapper, "Cache entry should not be null");
        List<ProjectDto> cachedResult = (List<ProjectDto>) wrapper.get();

        assertNotNull(cachedResult, "Cache should contain the projects");
        assertEquals(firstCallResult, cachedResult);

        List<ProjectDto> secondCallResult = projectService.getAllProjects(companyId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testGetProjectUsersCache() {

        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.saveUsers();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        List<UserDto> firstCallResult = projectService.getProjectUsers(projectId, requestId);

        Cache cache = cacheManager.getCache("project-users");
        assertNotNull(cache, "Cache should not be null");

        Cache.ValueWrapper wrapper = cache.get(projectId);
        assertNotNull(wrapper, "Cache entry should not be null");
        List<UserDto> cachedResult = (List<UserDto>) wrapper.get();

        assertEquals(firstCallResult, cachedResult, "Cache should contain the correct value");

        List<UserDto> secondCallResult = projectService.getProjectUsers(projectId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testCreateProjectCache() {
        dataLoader.loadProjectCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Long companyId = dataLoader.company1.getId();

        Cache projectsCache = cacheManager.getCache("projects");

        projectsCache.put(companyId, dataLoader.company1);

        assertNotNull(projectsCache, "Cache should not be null");

        projectService.createProject(dataLoader.projectCommand1, companyId, dataLoader.user1.getId());

        assertNull(projectsCache.get(companyId), "Cache should be evicted after creation");
    }

    @Test
    @Transactional
    public void testCacheEvictOnDelete() {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        Long projectId = dataLoader.projectA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        projectService.getProject(projectId, requestId);
        projectService.getAllProjects(companyId, requestId);

        Cache projectCache = cacheManager.getCache("project");
        Cache projectsCache = cacheManager.getCache("projects");
        Cache projectUserCache = cacheManager.getCache("project-users");
        Cache taskCache = cacheManager.getCache("tasks");

        projectUserCache.put(projectId, dataLoader.projectA1);
        taskCache.put(projectId, dataLoader.projectA1);

        assertNotNull(projectCache.get(projectId, ProjectDto.class), "Cache should contain the project");
        assertNotNull(projectsCache.get(companyId), "Cache should contain the project");
        assertNotNull(projectUserCache.get(projectId), "Cache should contain the project");
        assertNotNull(taskCache.get(projectId), "Cache should contain the project");

        // Evict cache
        projectService.deleteProject(projectId, companyId,requestId);

        // Verify cache evicted
        assertNull(projectCache.get(projectId, ProjectDto.class), "Cache should be evicted after delete");
        assertNull(projectUserCache.get(projectId), "Cache should be evicted after delete");
        assertNull(taskCache.get(projectId), "Cache should be evicted after delete");
        assertNull(projectsCache.get(companyId), "Cache should be evicted after delete");
    }

    @Test
    @Transactional
    public void testCacheEvictOnUpdate() {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setProjectLead(dataLoader.user1.getId());
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();

        Long projectId = dataLoader.projectA1.getId();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        projectService.getProject(projectId, requestId);
        projectService.getAllProjects(companyId, requestId);

        Cache projectCache = cacheManager.getCache("project");
        Cache projectsCache = cacheManager.getCache("projects");
        Cache projectUserCache = cacheManager.getCache("project-users");

        projectUserCache.put(projectId, dataLoader.projectA1);

        assertNotNull(projectCache.get(projectId, ProjectDto.class), "Cache should contain the project");
        assertNotNull(projectsCache.get(companyId), "Cache should contain the project");
        assertNotNull(projectUserCache.get(projectId), "Cache should contain the project");

        // Evict cache
        ProjectCommand projectCommand = ProjectCommand.builder()
                .projectName("new name")
                .projectCode(dataLoader.projectA1.getProjectCode())
                .description(dataLoader.projectA1.getDescription())
                .build();
        projectService.updateProject(dataLoader.projectA1.getId(), companyId, projectCommand, requestId);

        // Verify cache evicted
        assertNull(projectCache.get(projectId, ProjectDto.class), "Cache should be evicted after update");
        assertNull(projectUserCache.get(projectId), "Cache should be evicted after update");
        assertNull(projectsCache.get(companyId), "Cache should be evicted after update");
    }
}

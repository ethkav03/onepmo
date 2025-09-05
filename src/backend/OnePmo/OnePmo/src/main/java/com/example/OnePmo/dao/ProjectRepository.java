package com.example.OnePmo.dao;

import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.model.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<List<Project>> findByCompanyId(Long companyId);

    boolean existsByProjectCodeAndCompany(String projectCode, Company company);

    @Modifying
    @Transactional
    @Query("UPDATE Project p SET p.projectLead = NULL WHERE p.company.id = :companyId AND p.projectLead IN :removedMembers")
    void nullifyProjectLeads(Long companyId, List<Long> removedMembers);

    @Modifying
    @Transactional
    @Query("UPDATE Project p SET p.projectApprover = NULL WHERE p.company.id = :companyId AND p.projectApprover IN :removedMembers")
    void nullifyProjectApprovers(Long companyId, List<Long> removedMembers);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM project_member_ids WHERE user_id IN (:removedMembers) AND project_id IN (SELECT id FROM project WHERE company_id = :companyId)", nativeQuery = true)
    void removeMembersFromProjects(Long companyId, List<Long> removedMembers);
}

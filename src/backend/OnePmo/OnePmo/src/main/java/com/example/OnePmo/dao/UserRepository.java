package com.example.OnePmo.dao;

import com.example.OnePmo.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByEmailContainingIgnoreCase(String email);

    @Modifying
    @Query(value = "UPDATE app_user SET company_id = :companyId WHERE id IN :userIds", nativeQuery = true)
    void updateCompanyForUsers(@Param("userIds") List<Long> userIds, @Param("companyId") Long companyId);

    @Modifying
    @Query(value = " UPDATE user_departments SET department_name = :newName WHERE department_name = :name AND user_id IN (SELECT id FROM app_user WHERE company_id = :companyId)", nativeQuery = true)
    void updateDepartment(@Param("name") String name, @Param("newName") String newName, @Param("companyId") Long companyId);

    @Modifying
    @Query(value = " DELETE FROM user_departments WHERE department_name = :name AND user_id IN (SELECT id FROM app_user WHERE company_id = :companyId)", nativeQuery = true)
    void removeDepartment(@Param("name") String name, @Param("companyId") Long companyId);
}

    package com.example.OnePmo.dao;

    import com.example.OnePmo.model.entity.Department;
    import org.springframework.data.jpa.repository.JpaRepository;

    import java.util.List;
    import java.util.Optional;

    public interface DepartmentRepository extends JpaRepository<Department, Long> {
        Optional<List<Department>> findByCompanyId(Long companyId);
    }

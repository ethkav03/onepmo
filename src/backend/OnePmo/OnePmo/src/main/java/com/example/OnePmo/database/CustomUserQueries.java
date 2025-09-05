package com.example.OnePmo.database;

import com.example.OnePmo.dao.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserQueries {

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void addCompanyToUsers(List<Long> members, Long id) {
        userRepository.updateCompanyForUsers(members, id);
    }

    @Transactional
    public void removeCompanyFromUsers(List<Long> members) {
        userRepository.updateCompanyForUsers(members, null);
    }

    @Transactional
    public void updateDepartment(String name, String newName, Long companyId) {
        userRepository.updateDepartment(name, newName, companyId);
    }
    @Transactional
    public void removeDepartment(String name, Long companyId) {
        userRepository.removeDepartment(name, companyId);
    }
}

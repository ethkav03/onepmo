package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "app_user")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Convert(converter = EncryptionConverter.class)
    private String firstName;
    @Convert(converter = EncryptionConverter.class)
    private String lastName;
    private String email;
    private String picture;
    private Long companyId;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_departments", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "department_name")
    @Builder.Default
    private List<String> departmentNames = new ArrayList<>();
    @Getter
    private boolean admin;

    public User(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.departmentNames = new ArrayList<>();
        this.admin = false;
    }

}


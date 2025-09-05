package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "company")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Convert(converter = EncryptionConverter.class)
    private String name;
    private Long ownerId;
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    @ToString.Exclude
    private List<Department> departments = new ArrayList<>();

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<Project> projects = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "company_members", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "member_id")
    @Builder.Default
    private List<Long> members = new ArrayList<>();


    public Company(String name, Long ownerId) {
        this.name = name;
        this.ownerId = ownerId;
        this.departments = new ArrayList<>();
        this.projects = new ArrayList<>();
        this.members = new ArrayList<>();
    }

    public void addMember(Long member) {
        this.members.add(member);
    }

}


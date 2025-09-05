package com.example.OnePmo.model.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class CompanyCommandTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testCompanyCommand_Builder() {
        // Given a CompanyCommand built by the builder
        CompanyCommand companyCommand = CompanyCommand.builder()
                .name("Test Company")
                .build();

        // Then assert the values are correct
        assertThat(companyCommand.getName()).isEqualTo("Test Company");
    }

    @Test
    public void testCompanyCommand_Constructor() {
        // Given a CompanyCommand using the constructor
        CompanyCommand companyCommand = new CompanyCommand("Test Company");

        // Then assert the values are correct
        assertThat(companyCommand.getName()).isEqualTo("Test Company");
    }

    @Test
    public void testCompanyCommand_Setters() {
        // Given a CompanyCommand created with no-args constructor
        CompanyCommand companyCommand = new CompanyCommand();

        // When setting values
        companyCommand.setName("Updated Company");

        // Then assert the values are correct
        assertThat(companyCommand.getName()).isEqualTo("Updated Company");
    }
}
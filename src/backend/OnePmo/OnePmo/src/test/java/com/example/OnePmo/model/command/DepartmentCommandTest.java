package com.example.OnePmo.model.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class DepartmentCommandTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testDepartmentCommand_Builder() {
        // Given a DepartmentCommand created using the builder
        DepartmentCommand departmentCommand = DepartmentCommand.builder()
                .name("HR")
                .build();

        // Then assert the values are correct
        assertThat(departmentCommand.getName()).isEqualTo("HR");
    }

    @Test
    public void testDepartmentCommand_Constructor() {
        // Given a DepartmentCommand created using the constructor
        DepartmentCommand departmentCommand = new DepartmentCommand("HR");

        // Then assert the values are correct
        assertThat(departmentCommand.getName()).isEqualTo("HR");
    }

    @Test
    public void testDepartmentCommand_NoArgsConstructorAndSetters() {
        // Given a DepartmentCommand created with no args constructor
        DepartmentCommand departmentCommand = new DepartmentCommand();

        // When setting new values
        departmentCommand.setName("Marketing");

        // Then assert the new values are correct
        assertThat(departmentCommand.getName()).isEqualTo("Marketing");
    }
}

package com.example.OnePmo.model.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class UserCommandTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testUserCommand_Constructor() {

        // Given a UserCommand created using the constructor
        UserCommand userCommand = new UserCommand("John", "Doe", "john.doe@example.com", "Key");

        // Then assert the values are correct
        assertThat(userCommand.getFirstName()).isEqualTo("John");
        assertThat(userCommand.getLastName()).isEqualTo("Doe");
        assertThat(userCommand.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userCommand.getEmailFormatKey()).isEqualTo("Key");
    }

    @Test
    public void testUserCommand_Builder() {

        // Given a UserCommand created with the builder
        UserCommand userCommand = UserCommand.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .emailFormatKey("Key")
                .build();

        // Then assert the values are correct
        assertThat(userCommand.getFirstName()).isEqualTo("John");
        assertThat(userCommand.getLastName()).isEqualTo("Doe");
        assertThat(userCommand.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userCommand.getEmailFormatKey()).isEqualTo("Key");
    }

    @Test
    public void testUserCommand_Setters() {

        // Given a UserCommand created with the no args constructor
        UserCommand userCommand = new UserCommand();

        // When setting new values
        userCommand.setFirstName("Jane");
        userCommand.setLastName("Smith");
        userCommand.setEmail("jane.smith@example.com");
        userCommand.setEmailFormatKey("Key1");

        // Then assert the new values are correct
        assertThat(userCommand.getFirstName()).isEqualTo("Jane");
        assertThat(userCommand.getLastName()).isEqualTo("Smith");
        assertThat(userCommand.getEmail()).isEqualTo("jane.smith@example.com");
        assertThat(userCommand.getEmailFormatKey()).isEqualTo("Key1");
    }
}

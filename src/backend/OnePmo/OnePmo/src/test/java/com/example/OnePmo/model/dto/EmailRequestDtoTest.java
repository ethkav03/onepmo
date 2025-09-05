package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
public class EmailRequestDtoTest {

    @Test
    void testEmailRequestDto_GetterAndSetter() {
        EmailRequestDto dto = new EmailRequestDto();
        String prompt = "Write an email";

        dto.setUserPrompt(prompt);

        assertEquals(prompt, dto.getUserPrompt());
    }

    @Test
    void testEmailRequestDto_NoArgsConstructor() {
        EmailRequestDto dto = new EmailRequestDto();
        assertNull(dto.getUserPrompt());
    }
}


package com.cinema.localization;

import com.cinema.application.features.auth.commands.login.LoginUserCommandHandler;
import com.cinema.application.features.auth.commands.register.RegisterUserCommandHandler;
import com.cinema.infrastructure.config.MessageSourceConfig;
import com.cinema.infrastructure.localization.LocalizationService;
import com.cinema.presentation.controller.AuthController;
import com.cinema.presentation.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({GlobalExceptionHandler.class, MessageSourceConfig.class, LocalizationService.class})
class LocalizationErrorResponseTest {
    @Autowired MockMvc mockMvc;

    @MockitoBean RegisterUserCommandHandler registerUserCommandHandler;
    @MockitoBean LoginUserCommandHandler loginUserCommandHandler;

    @Test
    void shouldReturnTurkishValidationMessage() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .header("Accept-Language", "tr")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(content().string(not(containsString("Validation error"))));
    }

    @Test
    void shouldReturnEnglishValidationMessage() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .header("Accept-Language", "en")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(content().string(containsString("Validation error")));
    }
}

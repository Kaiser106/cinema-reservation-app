package com.cinema.authorization;

import com.cinema.infrastructure.security.SecurityConfiguration;
import com.cinema.infrastructure.security.SecurityUserDetailsService;
import com.cinema.presentation.controller.AdminController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminController.class)
@Import(SecurityConfiguration.class)
class RoleBasedAuthorizationTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SecurityUserDetailsService securityUserDetailsService;

    @Test
    void anonymousUserIsRejected() throws Exception {
        mockMvc.perform(get("/api/admin/health"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "customer@cinema.com", roles = "CUSTOMER")
    void customerCannotAccessAdminOperations() throws Exception {
        mockMvc.perform(get("/api/admin/health"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff@cinema.com", roles = "STAFF")
    void staffCannotAccessAdminOperations() throws Exception {
        mockMvc.perform(get("/api/admin/health"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@cinema.com", roles = "ADMIN")
    void adminCanAccessAdminOperations() throws Exception {
        mockMvc.perform(get("/api/admin/health"))
                .andExpect(status().isOk());
    }
}

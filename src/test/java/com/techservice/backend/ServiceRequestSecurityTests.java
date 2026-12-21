package com.techservice.backend;

import com.techservice.backend.config.SecurityConfig;
import com.techservice.backend.controller.ServiceRequestController;
import com.techservice.backend.security.CustomUserDetailsService;
import com.techservice.backend.security.JwtService;
import com.techservice.backend.security.RestAccessDeniedHandler;
import com.techservice.backend.security.RestAuthenticationEntryPoint;
import com.techservice.backend.service.ServiceRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ServiceRequestController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
@TestPropertySource(properties = "app.cors.allowed-origins=http://localhost:5173")
class ServiceRequestSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ServiceRequestService serviceRequestService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void unauthenticatedUserCannotListRequests() throws Exception {
        mockMvc.perform(get("/api/solicitudes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanListRequests() throws Exception {
        when(serviceRequestService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/solicitudes").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(authenticated());
    }

    @Test
    void nonAdminCannotReadOrUpdateRequests() throws Exception {
        mockMvc.perform(get("/api/solicitudes/1").with(user("staff").roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/solicitudes/1/status")
                        .with(user("staff").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"LISTO\"}"))
                .andExpect(status().isForbidden());
    }
}

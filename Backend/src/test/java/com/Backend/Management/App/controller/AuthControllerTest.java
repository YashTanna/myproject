package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.dto.LoginDto;
import com.Backend.Management.App.dto.LoginResponseDto;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.exception.InvalidEmailPasswordException;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.service.AuthService;
import com.Backend.Management.App.service.JwtService;
import com.Backend.Management.App.service.MyUserDetailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private MyUserDetailService myUserDetailService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturn200_whenLoginSuccessful() throws Exception {
        LoginResponseDto response = new LoginResponseDto(
                1L,
                "John Doe",
                "test@gmail.com",
                Set.of(Role.EMPLOYEE),
                "jwt-token"
        );

        when(authService.verify(any(LoginDto.class))).thenReturn(response);

        LoginDto request = new LoginDto("test@gmail.com", "password");

        mockMvc.perform(post("/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("test@gmail.com"))
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void shouldReturn400_whenValidationFails() throws Exception {
        LoginDto request = new LoginDto("", "");
        mockMvc.perform(post("/public/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn401_whenInvalidCreadentials() throws Exception {
        when(authService.verify(any(LoginDto.class)))
                .thenThrow(new InvalidEmailPasswordException("Invalid email and password."));

        LoginDto request = new LoginDto("test@gmail.com", "wrong-password");

        mockMvc.perform(post("/public/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isUnauthorized());
    }

}
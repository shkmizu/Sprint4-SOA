package com.reveste.api.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reveste.api.dto.AuthDTO;
import com.reveste.api.entity.User;
import com.reveste.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para AuthController.
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController - Testes de Integração")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Limpa o banco de dados
        userRepository.deleteAll();

        // Cria usuário de teste
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setFullName("Test User");
        testUser.setRole(User.Role.USER);
        testUser.setEnabled(true);
        
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("Deve fazer login com sucesso usando username")
    void shouldLoginSuccessfullyWithUsername() throws Exception {
        // Given
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("password123");

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")))
                .andExpect(jsonPath("$.user.username", is("testuser")))
                .andExpect(jsonPath("$.user.email", is("test@example.com")))
                .andExpect(jsonPath("$.expiresIn", notNullValue()));
    }

    @Test
    @DisplayName("Deve fazer login com sucesso usando email")
    void shouldLoginSuccessfullyWithEmail() throws Exception {
        // Given
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("test@example.com");
        loginRequest.setPassword("password123");

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.user.username", is("testuser")));
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao fazer login com credenciais inválidas")
    void shouldReturn400WhenLoginWithInvalidCredentials() throws Exception {
        // Given
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("wrongpassword");

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Business Rule Violation")))
                .andExpect(jsonPath("$.message", is("Credenciais inválidas")));
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao fazer login com usuário inexistente")
    void shouldReturn400WhenLoginWithNonExistentUser() throws Exception {
        // Given
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("nonexistent");
        loginRequest.setPassword("password123");

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Business Rule Violation")))
                .andExpect(jsonPath("$.message", is("Usuário não encontrado")));
    }

    @Test
    @DisplayName("Deve registrar usuário com sucesso")
    void shouldRegisterUserSuccessfully() throws Exception {
        // Given
        AuthDTO.RegisterRequest registerRequest = new AuthDTO.RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFullName("New User");
        registerRequest.setRole(User.Role.USER);

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message", is("Usuário registrado com sucesso")))
                .andExpect(jsonPath("$.user.username", is("newuser")))
                .andExpect(jsonPath("$.user.email", is("newuser@example.com")))
                .andExpect(jsonPath("$.user.fullName", is("New User")));
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao registrar usuário com username existente")
    void shouldReturn400WhenRegisteringWithExistingUsername() throws Exception {
        // Given
        AuthDTO.RegisterRequest registerRequest = new AuthDTO.RegisterRequest();
        registerRequest.setUsername("testuser"); // Username já existe
        registerRequest.setEmail("different@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFullName("Different User");

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Business Rule Violation")))
                .andExpect(jsonPath("$.message", containsString("Username já existe")));
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao registrar usuário com email existente")
    void shouldReturn400WhenRegisteringWithExistingEmail() throws Exception {
        // Given
        AuthDTO.RegisterRequest registerRequest = new AuthDTO.RegisterRequest();
        registerRequest.setUsername("differentuser");
        registerRequest.setEmail("test@example.com"); // Email já existe
        registerRequest.setPassword("password123");
        registerRequest.setFullName("Different User");

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Business Rule Violation")))
                .andExpect(jsonPath("$.message", containsString("Email já existe")));
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao registrar usuário com dados inválidos")
    void shouldReturn400WhenRegisteringWithInvalidData() throws Exception {
        // Given
        AuthDTO.RegisterRequest registerRequest = new AuthDTO.RegisterRequest();
        registerRequest.setUsername(""); // Username vazio
        registerRequest.setEmail("invalid-email"); // Email inválido
        registerRequest.setPassword("123"); // Senha muito curta
        registerRequest.setFullName(""); // Nome vazio

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.validationErrors", notNullValue()));
    }

    @Test
    @DisplayName("Deve validar token com sucesso")
    void shouldValidateTokenSuccessfully() throws Exception {
        // Given - Primeiro faz login para obter um token
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("password123");

        String loginResponse = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthDTO.LoginResponse loginResponseObj = objectMapper.readValue(loginResponse, AuthDTO.LoginResponse.class);
        String token = loginResponseObj.getToken();

        // When & Then - Valida o token
        AuthDTO.TokenValidationRequest validationRequest = new AuthDTO.TokenValidationRequest();
        validationRequest.setToken(token);

        mockMvc.perform(post("/auth/validate-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validationRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(true)))
                .andExpect(jsonPath("$.username", is("testuser")))
                .andExpect(jsonPath("$.expiresIn", notNullValue()));
    }

    @Test
    @DisplayName("Deve retornar token inválido para token malformado")
    void shouldReturnInvalidForMalformedToken() throws Exception {
        // Given
        AuthDTO.TokenValidationRequest validationRequest = new AuthDTO.TokenValidationRequest();
        validationRequest.setToken("invalid.token.here");

        // When & Then
        mockMvc.perform(post("/auth/validate-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validationRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid", is(false)))
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    @DisplayName("Deve fazer logout com sucesso")
    void shouldLogoutSuccessfully() throws Exception {
        // Given - Primeiro faz login para obter um token
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("password123");

        String loginResponse = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthDTO.LoginResponse loginResponseObj = objectMapper.readValue(loginResponse, AuthDTO.LoginResponse.class);
        String token = loginResponseObj.getToken();

        // When & Then - Faz logout
        mockMvc.perform(post("/auth/logout")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("Logout realizado com sucesso"));
    }

    @Test
    @DisplayName("Deve retornar status da API")
    void shouldReturnApiStatus() throws Exception {
        // When & Then
        mockMvc.perform(get("/auth/status"))
                .andExpect(status().isOk())
                .andExpect(content().string("API de Autenticação funcionando"));
    }

    @Test
    @DisplayName("Deve retornar informações do usuário atual com token válido")
    void shouldReturnCurrentUserInfoWithValidToken() throws Exception {
        // Given - Primeiro faz login para obter um token
        AuthDTO.LoginRequest loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("password123");

        String loginResponse = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthDTO.LoginResponse loginResponseObj = objectMapper.readValue(loginResponse, AuthDTO.LoginResponse.class);
        String token = loginResponseObj.getToken();

        // When & Then - Obtém informações do usuário atual
        mockMvc.perform(get("/auth/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Usuário autenticado: testuser")));
    }

    @Test
    @DisplayName("Deve retornar 401 ao acessar /me sem token")
    void shouldReturn401WhenAccessingMeWithoutToken() throws Exception {
        // When & Then
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Não autenticado"));
    }
}
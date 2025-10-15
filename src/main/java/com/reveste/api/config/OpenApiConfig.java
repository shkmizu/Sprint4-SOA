package com.reveste.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do SpringDoc OpenAPI (Swagger) para documentação automática da API.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas pela configuração da documentação da API
 * - Open/Closed: Extensível para novas configurações de documentação
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    /**
     * Configuração principal do OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort + contextPath)
                                .description("Servidor de Desenvolvimento"),
                        new Server()
                                .url("https://api.reveste.com" + contextPath)
                                .description("Servidor de Produção")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", createAPIKeyScheme()));
    }

    /**
     * Informações da API
     */
    private Info apiInfo() {
        return new Info()
                .title("ReVeste API")
                .description("""
                        ## Sistema SOA para Gestão Sustentável de Moda
                        
                        Esta API implementa um sistema completo de autenticação e autorização segura 
                        usando JWT (JSON Web Tokens) e Spring Security, seguindo os princípios SOLID 
                        e as melhores práticas de desenvolvimento.
                        
                        ### Características Principais:
                        - **Autenticação JWT**: Sistema seguro de autenticação baseado em tokens
                        - **Autorização baseada em roles**: Controle de acesso granular
                        - **Criptografia BCrypt**: Senhas criptografadas com algoritmo seguro
                        - **Validação robusta**: Validação completa de dados de entrada
                        - **Tratamento de erros**: Sistema centralizado de tratamento de exceções
                        - **Documentação automática**: Documentação interativa com Swagger/OpenAPI
                        - **Testes automatizados**: Cobertura completa de testes unitários e de integração
                        
                        ### Como usar:
                        1. **Registre-se** usando o endpoint `/auth/register`
                        2. **Faça login** usando o endpoint `/auth/login` para obter um token JWT
                        3. **Use o token** no header `Authorization: Bearer <token>` para acessar endpoints protegidos
                        
                        ### Roles disponíveis:
                        - **USER**: Usuário padrão com acesso básico
                        - **MODERATOR**: Usuário com permissões moderadas
                        - **ADMIN**: Administrador com acesso completo
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Equipe ReVeste")
                        .email("contato@reveste.com")
                        .url("https://reveste.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    /**
     * Configuração do esquema de segurança JWT
     */
    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("""
                        **Como obter o token JWT:**
                        
                        1. Registre-se usando `POST /auth/register` ou
                        2. Faça login usando `POST /auth/login`
                        3. Copie o token retornado no campo `token`
                        4. Clique no botão "Authorize" acima
                        5. Cole o token no campo (sem o prefixo "Bearer ")
                        6. Clique em "Authorize"
                        
                        **Exemplo de uso manual:**
                        ```
                        Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
                        ```
                        """);
    }
}


# ReVeste API - Sistema SOA com Spring Boot

## 📋 Descrição do Projeto

O **ReVeste API** é um sistema completo de autenticação e autorização desenvolvido em Java Spring Boot 17, implementando os princípios SOLID e as melhores práticas de desenvolvimento de software. O projeto demonstra a implementação de um sistema SOA (Service-Oriented Architecture) robusto e seguro, com foco em sustentabilidade e gestão de moda.

### 🎯 Características Principais

- **Autenticação JWT**: Sistema seguro de autenticação baseado em tokens JSON Web Token
- **Autorização baseada em roles**: Controle de acesso granular com roles USER, MODERATOR e ADMIN
- **Criptografia BCrypt**: Senhas criptografadas com algoritmo BCrypt de alta segurança (força 12)
- **Validação robusta**: Validação completa de dados usando Bean Validation (JSR-303)
- **Tratamento de erros**: Sistema centralizado de tratamento de exceções com respostas padronizadas
- **Documentação automática**: Documentação interativa da API com Swagger/OpenAPI 3.0
- **Testes automatizados**: Cobertura completa com testes unitários e de integração
- **Princípios SOLID**: Arquitetura limpa seguindo todos os princípios SOLID
- **Configuração CORS**: Suporte completo para requisições cross-origin

### 🏗️ Arquitetura do Sistema

O projeto segue uma arquitetura em camadas bem definida:

```
src/main/java/com/reveste/api/
├── config/          # Configurações (Security, OpenAPI, ModelMapper)
├── controller/      # Controllers REST (Auth, User, Public)
├── dto/            # Data Transfer Objects
├── entity/         # Entidades JPA
├── exception/      # Exceções customizadas e handlers
├── repository/     # Repositórios JPA
├── security/       # Componentes de segurança (JWT, Filtros)
├── service/        # Serviços de negócio
└── util/           # Utilitários
```

## 🚀 Tecnologias Utilizadas

| Tecnologia | Versão | Descrição |
|------------|--------|-----------|
| Java | 17 | Linguagem de programação |
| Spring Boot | 3.4.0 | Framework principal |
| Spring Security | 6.x | Segurança e autenticação |
| Spring Data JPA | 3.x | Persistência de dados |
| H2 Database | 2.x | Banco de dados em memória (desenvolvimento) |
| JWT (JJWT) | 0.12.3 | JSON Web Tokens |
| SpringDoc OpenAPI | 2.3.0 | Documentação da API |
| ModelMapper | 3.2.0 | Mapeamento de objetos |
| Lombok | 1.18.x | Redução de código boilerplate |
| JUnit 5 | 5.x | Testes unitários |
| Mockito | 5.x | Mocks para testes |
| Maven | 3.6+ | Gerenciamento de dependências |

## 📦 Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

- **Java 17** ou superior
- **Maven 3.6** ou superior
- **Git** (para clonar o repositório)
- **IDE** de sua preferência (IntelliJ IDEA, Eclipse, VS Code)

### Verificando as Instalações

```bash
# Verificar Java
java -version

# Verificar Maven
mvn -version

# Verificar Git
git --version
```

## 🛠️ Instalação e Configuração

### 1. Clone do Repositório

```bash
git clone <url-do-repositorio>
cd reveste-spring-boot
```

### 2. Compilação do Projeto

```bash
# Limpar e compilar o projeto
mvn clean compile

# Ou compilar e executar testes
mvn clean test
```

### 3. Instalação de Dependências

```bash
# Baixar todas as dependências
mvn dependency:resolve
```

## ▶️ Como Executar a Aplicação

### Método 1: Via Maven (Recomendado)

```bash
# Executar a aplicação
mvn spring-boot:run
```

### Método 2: Via JAR

```bash
# Gerar o JAR
mvn clean package -DskipTests

# Executar o JAR
java -jar target/reveste-api-0.0.1-SNAPSHOT.jar
```

### Método 3: Via IDE

1. Importe o projeto na sua IDE
2. Localize a classe `ReVesteApiApplication.java`
3. Execute como aplicação Java

### 🌐 Acessando a Aplicação

Após iniciar a aplicação, ela estará disponível em:

- **API Base URL**: `http://localhost:8080/api`
- **Documentação Swagger**: `http://localhost:8080/api/swagger-ui.html`
- **API Docs JSON**: `http://localhost:8080/api/api-docs`
- **Console H2**: `http://localhost:8080/api/h2-console`
- **Health Check**: `http://localhost:8080/api/public/health`

## 📚 Documentação da API

### Swagger/OpenAPI

A documentação completa da API está disponível através do Swagger UI:

**URL**: `http://localhost:8080/api/swagger-ui.html`

A documentação inclui:
- Descrição detalhada de todos os endpoints
- Exemplos de requisições e respostas
- Esquemas de dados (DTOs)
- Códigos de status HTTP
- Autenticação JWT integrada

### Endpoints Principais

#### 🔐 Autenticação (`/auth`)

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| POST | `/auth/register` | Registrar novo usuário | Não |
| POST | `/auth/login` | Login de usuário | Não |
| POST | `/auth/logout` | Logout de usuário | Sim |
| POST | `/auth/validate-token` | Validar token JWT | Não |
| GET | `/auth/me` | Informações do usuário atual | Sim |
| GET | `/auth/status` | Status da API | Não |

#### 👥 Usuários (`/users`)

| Método | Endpoint | Descrição | Permissão |
|--------|----------|-----------|-----------|
| GET | `/users` | Listar usuários | ADMIN |
| POST | `/users` | Criar usuário | ADMIN |
| GET | `/users/{id}` | Buscar usuário por ID | ADMIN ou próprio usuário |
| PUT | `/users/{id}` | Atualizar usuário | ADMIN ou próprio usuário |
| DELETE | `/users/{id}` | Deletar usuário | ADMIN |
| GET | `/users/profile` | Perfil do usuário atual | Autenticado |
| PATCH | `/users/{id}/change-password` | Alterar senha | ADMIN ou próprio usuário |

#### 🌐 Públicos (`/public`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/public/health` | Health check |
| GET | `/public/info` | Informações da API |
| GET | `/public/demo` | Demonstração da API |
| GET | `/public/resources` | Lista de recursos |

## 🔑 Autenticação e Autorização

### Como Usar a Autenticação JWT

1. **Registre-se** ou **faça login** para obter um token:

```bash
# Registro
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "usuario_teste",
    "email": "teste@example.com",
    "password": "senha123",
    "fullName": "Usuário Teste"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "usuario_teste",
    "password": "senha123"
  }'
```

2. **Use o token** nos headers das requisições:

```bash
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer SEU_TOKEN_JWT_AQUI"
```

### Roles e Permissões

| Role | Descrição | Permissões |
|------|-----------|------------|
| **USER** | Usuário padrão | Acesso ao próprio perfil, alteração de dados pessoais |
| **MODERATOR** | Moderador | Permissões de USER + moderação de conteúdo |
| **ADMIN** | Administrador | Acesso completo ao sistema, gerenciamento de usuários |

## 🧪 Executando os Testes

### Testes Unitários

```bash
# Executar apenas testes unitários
mvn test -Dtest="**/*Test"
```

### Testes de Integração

```bash
# Executar apenas testes de integração
mvn test -Dtest="**/*IntegrationTest"
```

### Todos os Testes

```bash
# Executar todos os testes
mvn test

# Executar testes com relatório de cobertura
mvn test jacoco:report
```

### Relatório de Cobertura

Após executar os testes com JaCoCo, o relatório estará disponível em:
`target/site/jacoco/index.html`

## 🔧 Configuração

### Arquivo de Configuração Principal

O arquivo `src/main/resources/application.yml` contém todas as configurações:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:h2:mem:reveste_db
    username: sa
    password: password
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

jwt:
  secret: mySecretKey123456789012345678901234567890
  expiration: 86400000 # 24 horas
```

### Configurações de Ambiente

Para diferentes ambientes, você pode criar arquivos específicos:

- `application-dev.yml` (desenvolvimento)
- `application-prod.yml` (produção)
- `application-test.yml` (testes)

Execute com perfil específico:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 🐛 Solução de Problemas

### Problemas Comuns

#### 1. Erro de Porta em Uso

```
Port 8080 was already in use
```

**Solução**: Altere a porta no `application.yml` ou mate o processo:

```bash
# Encontrar processo na porta 8080
lsof -i :8080

# Matar processo
kill -9 <PID>
```

#### 2. Erro de Memória

```
OutOfMemoryError: Java heap space
```

**Solução**: Aumente a memória da JVM:

```bash
export MAVEN_OPTS="-Xmx1024m -XX:MaxPermSize=256m"
mvn spring-boot:run
```

#### 3. Erro de Dependências

```
Could not resolve dependencies
```

**Solução**: Limpe e reinstale as dependências:

```bash
mvn clean
mvn dependency:purge-local-repository
mvn install
```

### Logs e Debugging

#### Habilitar Logs Detalhados

Adicione no `application.yml`:

```yaml
logging:
  level:
    com.reveste.api: DEBUG
    org.springframework.security: DEBUG
```

#### Acessar Console H2

1. Acesse: `http://localhost:8080/api/h2-console`
2. JDBC URL: `jdbc:h2:mem:reveste_db`
3. Username: `sa`
4. Password: `password`

## 📊 Monitoramento

### Actuator Endpoints

A aplicação inclui endpoints de monitoramento:

- **Health**: `http://localhost:8080/api/actuator/health`
- **Info**: `http://localhost:8080/api/actuator/info`
- **Metrics**: `http://localhost:8080/api/actuator/metrics`

### Métricas Customizadas

O sistema coleta métricas de:
- Número de logins por hora
- Tempo de resposta dos endpoints
- Número de usuários ativos
- Erros de autenticação

## 🚀 Deploy em Produção

### Preparação para Produção

1. **Configure banco de dados externo** (PostgreSQL, MySQL):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/reveste_prod
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate
```

2. **Configure variáveis de ambiente**:

```bash
export JWT_SECRET="seu-secret-super-seguro-aqui"
export DB_USERNAME="usuario_db"
export DB_PASSWORD="senha_db"
```

3. **Gere o JAR de produção**:

```bash
mvn clean package -Pprod -DskipTests
```

### Docker (Opcional)

Crie um `Dockerfile`:

```dockerfile
FROM openjdk:17-jre-slim
COPY target/reveste-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Execute:

```bash
docker build -t reveste-api .
docker run -p 8080:8080 reveste-api
```

## 👥 Equipe

RM98827 - André Sóler 
RM551869 - Fabrizio Maia 
RM98307 - João Pedro Marques 
RM551684 - Victor Asfur 
RM550390 - Vitor Shimizu


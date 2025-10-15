# 🚀 Guia de Instalação - ReVeste API

## Passo a Passo para Executar o Sistema

### 1️⃣ Verificar Pré-requisitos

Antes de começar, verifique se você tem os seguintes softwares instalados:

```bash
# Verificar Java 17+
java -version
# Deve mostrar: openjdk version "17.x.x" ou superior

# Verificar Maven 3.6+
mvn -version
# Deve mostrar: Apache Maven 3.6.x ou superior
```

**Se não tiver instalado:**

#### No Ubuntu/Debian:
```bash
sudo apt update
sudo apt install openjdk-17-jdk maven
```

#### No Windows:
1. Baixe o Java 17 JDK do site da Oracle ou OpenJDK
2. Baixe o Maven do site oficial
3. Configure as variáveis de ambiente JAVA_HOME e MAVEN_HOME

#### No macOS:
```bash
brew install openjdk@17 maven
```

### 2️⃣ Extrair o Projeto

```bash
# Extrair o arquivo ZIP
unzip ReVeste-SpringBoot-System.zip

# Entrar no diretório
cd reveste-spring-boot
```

### 3️⃣ Compilar o Projeto

```bash
# Limpar e compilar
mvn clean compile

# Ou compilar com testes
mvn clean test
```

### 4️⃣ Executar a Aplicação

#### Opção A: Via Maven (Recomendado)
```bash
mvn spring-boot:run
```

#### Opção B: Via JAR
```bash
# Gerar o JAR
mvn clean package -DskipTests

# Executar o JAR
java -jar target/reveste-api-0.0.1-SNAPSHOT.jar
```

### 5️⃣ Verificar se está Funcionando

Abra seu navegador e acesse:

- **API Health Check**: http://localhost:8080/api/public/health
- **Documentação Swagger**: http://localhost:8080/api/swagger-ui.html

Se você ver uma resposta JSON no health check e a interface do Swagger, está tudo funcionando!

### 6️⃣ Testar a API

#### Registrar um usuário:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@reveste.com",
    "password": "admin123",
    "fullName": "Administrador",
    "role": "ADMIN"
  }'
```

#### Fazer login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "admin",
    "password": "admin123"
  }'
```

### 7️⃣ Executar Testes

```bash
# Todos os testes
mvn test

# Apenas testes unitários
mvn test -Dtest="**/*Test"

# Apenas testes de integração
mvn test -Dtest="**/*IntegrationTest"
```

## 🔧 Solução de Problemas

### Problema: Porta 8080 em uso
```bash
# Encontrar processo na porta
lsof -i :8080

# Matar processo
kill -9 <PID>

# Ou alterar porta no application.yml
server:
  port: 8081
```

### Problema: Erro de memória
```bash
export MAVEN_OPTS="-Xmx1024m"
mvn spring-boot:run
```

### Problema: Dependências não baixam
```bash
mvn clean
mvn dependency:purge-local-repository
mvn install
```

## 📱 Acessos Importantes

| Recurso | URL | Descrição |
|---------|-----|-----------|
| API Base | http://localhost:8080/api | URL base da API |
| Swagger UI | http://localhost:8080/api/swagger-ui.html | Documentação interativa |
| H2 Console | http://localhost:8080/api/h2-console | Console do banco H2 |
| Health Check | http://localhost:8080/api/public/health | Verificação de saúde |
| API Docs | http://localhost:8080/api/api-docs | Documentação JSON |

## 🎯 Próximos Passos

1. **Explore a documentação Swagger** para entender todos os endpoints
2. **Teste os endpoints** usando o Swagger UI ou Postman
3. **Examine o código** para entender a arquitetura
4. **Execute os testes** para ver a cobertura
5. **Personalize** conforme suas necessidades

## 📞 Suporte

Se encontrar problemas:
1. Verifique os logs no terminal
2. Consulte a documentação no README.md
3. Verifique se todas as dependências estão instaladas
4. Teste com uma instalação limpa do Java e Maven

**Boa sorte! 🚀**


🎬 Streaming API
API RESTful de streaming com autenticação JWT, controle de acesso por roles, refresh token com rotation e configuração de CORS.

🚀 Tecnologias

Java 21
Spring Boot 3.5.14
Spring Security 6
JWT (jjwt 0.12.6)
Spring Data JPA + Hibernate
PostgreSQL 16
Flyway Migration
MapStruct 1.6.3
Lombok
SpringDoc OpenAPI (Swagger)
Docker + Docker Compose


🏗️ Arquitetura
src/main/java/com/washiner/streamingapi/
├── config/          → JWT, Security, CORS, Swagger
├── controller/      → endpoints REST
├── domain/
│   ├── entity/      → entidades JPA
│   └── enums/       → Role (ADMIN, USER)
├── dto/
│   ├── request/     → dados de entrada
│   └── response/    → dados de saída
├── exception/       → tratamento centralizado de erros
├── mapper/          → MapStruct (Entity ↔ DTO)
├── repository/      → acesso ao banco
└── service/         → lógica de negócio

🔐 Decisões de Arquitetura
JWT + Refresh Token Rotation
JWT com validade de 15 minutos para minimizar janela de ataque.
Refresh Token com validade de 7 dias armazenado no banco.
A cada renovação o token antigo é revogado e um novo é gerado
(Rotation) — impede uso de tokens roubados.
Roles
Dois níveis de acesso: ROLE_USER e ROLE_ADMIN.
A role é gravada como Claim dentro do JWT — o Spring Security
lê diretamente do token sem consultar o banco a cada requisição.
CORS
Origens permitidas configuradas explicitamente no SecurityConfig.
Apenas localhost:3000, localhost:4200 e localhost:5173 em desenvolvimento.
Em produção substituir pelo domínio real do frontend.
Deleção Lógica
Filmes não são deletados fisicamente — o campo ativo é marcado como false.
Preserva histórico e permite recuperação de dados.
Flyway como fonte da verdade
ddl-auto=validate — o Hibernate apenas valida as entidades contra o banco.
Quem cria e versiona as tabelas é o Flyway. Garante consistência entre ambientes.

📋 Endpoints
Autenticação — público
MétodoEndpointDescriçãoPOST/v1/auth/registerCadastrar novo usuárioPOST/v1/auth/loginLogin — retorna JWT + RefreshTokenPOST/v1/auth/refreshRenovar JWT com RefreshTokenPOST/v1/auth/logoutLogout — revoga RefreshToken
Filmes — autenticado
MétodoEndpointRoleDescriçãoGET/v1/filmesUSER, ADMINListar filmes ativosGET/v1/filmes/{id}USER, ADMINBuscar por idGET/v1/filmes/genero/{genero}USER, ADMINBuscar por gêneroPOST/v1/filmesADMINCadastrar filmePUT/v1/filmes/{id}ADMINAtualizar filmeDELETE/v1/filmes/{id}ADMINDesativar filme

▶️ Como rodar localmente
Pré-requisitos

Java 21
Docker Desktop

1. Clonar o repositório
   bashgit clone https://github.com/washiner/streaming-api.git
   cd streaming-api
2. Subir o banco
   bashdocker compose up -d
3. Rodar a aplicação
   bash./mvnw spring-boot:run
4. Acessar o Swagger
   http://localhost:8080/swagger-ui.html

🔑 Fluxo de autenticação
1. POST /v1/auth/register → cria usuário (role USER por padrão)
2. POST /v1/auth/login    → retorna accessToken + refreshToken
3. Usar accessToken no header: Authorization: Bearer <token>
4. Quando expirar → POST /v1/auth/refresh com o refreshToken
5. POST /v1/auth/logout   → invalida o refreshToken

🗄️ Banco de dados
TabelaDescriçãousuariosUsuários autenticáveisrefresh_tokensTokens de renovação de sessãofilmesCatálogo de filmesflyway_schema_historyHistórico de migrations

📚 Documentação
Swagger UI disponível em:
http://localhost:8080/swagger-ui.html
Clique em Authorize e cole o accessToken para testar endpoints protegidos.

👨‍💻 Autor
Washiner — washiner@email.com
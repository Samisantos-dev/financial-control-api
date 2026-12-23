# Sistema de Controle Financeiro

API REST para controle financeiro pessoal, desenvolvida com Java 21 e Spring
Boot. Oferece cadastro/login com JWT, gerenciamento de despesas e receitas e
isolamento dos dados pelo usuário autenticado.

## Funcionalidades

- Cadastro, login, consulta do próprio perfil (`GET /usuarios/me`), atualização
  e exclusão de usuário.
- Cadastro, edição, listagem, consulta, soma e exclusão de despesas.
- Cadastro, edição, listagem, consulta, soma e exclusão de receitas.
- Validação de requests, senhas BCrypt e autenticação stateless com JWT.

## Tecnologias

Java 21, Spring Boot 4.1.1, Spring Web, Spring Security, Spring Data JPA,
Hibernate, PostgreSQL, Jakarta Validation, JWT, Maven e Lombok.

## Executar localmente

Pré-requisitos: JDK 21 e PostgreSQL. Configure o banco por variáveis de
ambiente `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`. Configure também a
propriedade obrigatória `jwt.JWT_KEY` em uma fonte segura externa; ela não
está definida no `application.yaml` e não deve ser incluída no front-end ou
versionada.

No PowerShell, após configurar o banco e a chave no ambiente:

```powershell
.\mvnw.cmd spring-boot:run
```

Por padrão, a API usa a porta `8080`. Cadastro e login são públicos; as demais
rotas exigem `Authorization: Bearer <token>`.

## Testes

```powershell
.\mvnw.cmd test
```

O mapeamento da arquitetura, contratos da API e melhorias pendentes está em
[Documentacao.md](Documentacao.md).

O prompt pronto para criar o front-end está em
[PROMPT_FRONTEND.md](PROMPT_FRONTEND.md).

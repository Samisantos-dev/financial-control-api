# Sistema de Controle Financeiro

Aplicação de controle financeiro pessoal, desenvolvida com Java 21 e Spring
Boot. Inclui API REST e uma interface web para gerenciar despesas, receitas e
orçamentos mensais por categoria, com dados isolados por usuário autenticado.

## Funcionalidades

- Cadastro, login, consulta do próprio perfil (`GET /usuarios/me`), atualização
  e exclusão de usuário.
- Cadastro, edição, listagem, consulta, soma e exclusão de despesas.
- Cadastro, edição, listagem, consulta, soma e exclusão de receitas.
- Criação e consulta de limites mensais por categoria, com acompanhamento dos
  gastos e do valor restante.
- Validação de requests, senhas BCrypt e autenticação stateless com JWT.

## Interface web

Após iniciar a aplicação, acesse `http://localhost:8080/`, entre na sua conta
e use a seção **Orçamentos** para escolher um mês, criar um limite por categoria
e acompanhar o total gasto, o valor restante ou o quanto foi excedido. A tela
envia o token da sessão à API e atualiza os gastos do orçamento quando uma
despesa é adicionada ou removida.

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

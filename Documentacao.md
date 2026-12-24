# Mapeamento do projeto e prioridades

## Resumo

Este repositório contém uma API REST e uma interface web estática para controle
financeiro pessoal. O sistema oferece cadastro e login, despesas, receitas,
orçamentos mensais por categoria e proteção de dados por usuário autenticado.

**Stack:** Java 21, Spring Boot 4.1.1, Spring Web, Spring Data JPA/Hibernate,
PostgreSQL, Jakarta Validation, Spring Security, JWT, BCrypt, Maven e Lombok.
O `pom.xml` também configura Kotlin, mas não há fontes Kotlin na aplicação.

## Arquitetura e estrutura

```text
HTTP -> Controller -> Service -> Repository -> PostgreSQL
             |           |
            DTO      regras de negócio
             |
           Mapper <-> Model/Entity
```

Pacote-base: `com.example.sistemacontrolefinanceiro`.

| Pacote | Responsabilidade |
|---|---|
| `controller` | Rotas de usuários, despesas, receitas e orçamentos |
| `service` | Autenticação do usuário e regras de negócio |
| `repository` | Persistência e consultas JPA/JPQL |
| `model` / `entity` | Usuário, despesa, receita, orçamento e role |
| `dto/requestDTO` | Requests e validações |
| `dto/responseDTO` | Formatos de resposta sem expor entidades completas |
| `mapper` | Conversões entre DTOs e entidades |
| `config` | Spring Security, filtro JWT e emissão/validação de token |
| `enums` | Categoria, forma/status de pagamento e roles |
| `exception` | Tratamento global de validações e erros |
| `resources/static` | Interface web (HTML, CSS e JavaScript) servida pelo Spring |

## Modelo e regras

- **Usuario:** `id`, `nome`, `email`, senha BCrypt e roles. E-mail é único.
- **Despesa:** `id`, valor, descrição, data, vencimento, categoria, forma,
  status e usuário proprietário.
- **Receita:** `id`, valor, descrição, data e usuário proprietário.
- **Orçamento:** `id`, categoria, limite positivo, mês (`YYYY-MM`) e usuário
  proprietário. Cada usuário pode ter um orçamento por categoria em cada mês.
- **Categorias:** `ALIMENTACAO`, `TRANSPORTE`, `SAUDE`, `EDUCACAO`, `LAZER`,
  `MORADIA`.
- **Formas de pagamento:** `PIX`, `CARTAO_DEBITO`, `CARTAO_CREDITO`.
- **Status de despesa:** `PENDENTE`, `PAGO`, `ATRASADO`.

Valores monetários são `BigDecimal`; datas são `LocalDate` (`YYYY-MM-DD`). Requests de
receita e despesa validam descrição, valor positivo e campos de data. O status
da despesa é calculado pelo vencimento: vencida vira `ATRASADO`, vencimento
hoje ou futuro vira `PENDENTE`; `PAGO` é preservado.

## API implementada

Não há prefixo global `/api`; use a URL-base configurada (localmente,
normalmente `http://localhost:8080`). Rotas protegidas usam
`Authorization: Bearer <token>`.

### Usuários — `/usuarios`

| Método e rota | Acesso | Resultado |
|---|---|---|
| `POST /usuarios/cadastrar` | Público | Cadastra; retorna `id`, `nome` e `email` |
| `POST /usuarios/login` | Público | Recebe `email` e `senha`; retorna `token` e `expiracao` em milissegundos |
| `GET /usuarios/me` | Bearer token | Retorna perfil autenticado: `id`, `nome`, `email` |
| `PUT /usuarios/atualizar` | Bearer token na prática | Atualiza nome, e-mail e senha do próprio usuário |
| `DELETE /usuarios/deletar/{id}` ou `DELETE /usuarios/{id}` | Bearer token | Exclui somente a própria conta; resposta sem corpo |

Cadastro e atualização recebem `{ "nome": "...", "email": "...", "senha": "..." }`.
O DTO de resposta nunca inclui a senha. O login usa BCrypt e JWT stateless;
o tempo padrão do token é 900000 ms. O `GET /usuarios/me` foi adicionado para
que o front-end obtenha o ID sem confiar em um valor fixo.

### Despesas — `/despesas`

As consultas e alterações são limitadas ao usuário do token. Listagem e busca
retornam `DespesaResponseDTO`, sem serializar o objeto `Usuario`.

| Método e rota | Resultado |
|---|---|
| `POST /despesas/salvar` | Cria despesa |
| `PUT /despesas/atualizar/{id}` | Atualiza despesa própria |
| `GET /despesas/usuarios/{usuarioid}/` | Lista despesas próprias em DTO |
| `GET /despesas/usuarios/{usuarioid}/total` | Retorna soma decimal |
| `GET /despesas/usuarios/{usuarioid}/total-mes?mes=YYYY-MM` | Retorna soma das despesas no mês |
| `GET /despesas/despesas/{id}` | Busca despesa própria em DTO |
| `DELETE /despesas/remover` | Recebe `{ "id": 1 }` no corpo e remove despesa própria |

Request de despesa: `valor`, `descricao`, `data`, `dataVencimento`,
`categoriaEnum`, `formaPagamentoEnum`, `statusPagamentoEnum` opcional e
`usuarioId` opcional. O service associa a despesa ao usuário autenticado,
ignorando o ID de proprietário fornecido no request.

### Receitas — `/receita`

| Método e rota | Resultado |
|---|---|
| `POST /receita/salvar` | Cria receita do usuário autenticado |
| `PUT /receita/atualizar/{id}` | Atualiza receita própria |
| `GET /receita/usuarios/{usuarioid}` | Lista receitas próprias em DTO |
| `GET /receita/usuarios/{usuarioid}/total` | Retorna soma decimal; zero quando não há receitas |
| `GET /receita/usuarios/{usuarioid}/total-mes?mes=YYYY-MM` | Retorna soma das receitas no mês |
| `GET /receita/{id}` | Busca receita própria em DTO |
| `DELETE /receita/{id}` | Remove receita própria; resposta `204` |

Request de receita: `{ "descricao": "...", "valor": 100.00, "data": "YYYY-MM-DD" }`.

### Orçamentos — `/orcamentos`

Os orçamentos definem um limite de gastos por categoria e mês. Cada usuário
pode cadastrar um orçamento por categoria em cada mês; o gasto considera as
despesas registradas naquela categoria e período, independentemente do status
de pagamento. As duas rotas exigem autenticação.

| Método e rota | Resultado |
|---|---|
| `POST /orcamentos` | Cria orçamento para o usuário autenticado |
| `GET /orcamentos?mes=YYYY-MM` | Lista os orçamentos do mês com gasto, valor disponível e percentual utilizado |

Exemplo de request:

```json
{ "categoriaEnum": "ALIMENTACAO", "valorLimite": 500.00, "mes": "2026-12" }
```

O mês deve seguir o formato `YYYY-MM`, e o limite deve ser positivo. Tentar
cadastrar novamente a mesma categoria no mesmo mês retorna `409 Conflict`.
A resposta inclui `id`, `categoriaEnum`, `valorLimite`, `mes`, `valorGasto`,
`valorDisponivel` e `percentualUtilizado`. O valor disponível pode ser negativo
quando o limite foi excedido.

### Interface web

A página estática fica em `src/main/resources/static` e é servida na raiz da
aplicação (`/`). Depois do login, a seção **Orçamentos** permite escolher o mês,
consultar limites existentes e criar um limite para uma categoria. O navegador
envia o token Bearer junto às chamadas da API. Ao adicionar ou remover uma
despesa, a tela recarrega os orçamentos para refletir os gastos atualizados.

### Resumo do dashboard — `/dashboard`

`GET /dashboard/usuarios/{usuarioId}/resumo?mes=YYYY-MM` retorna o saldo total,
as receitas e despesas do mês informado e o percentual de despesas em relação
às receitas. Os cálculos são feitos pelo backend e a rota exige autenticação.
O proprietário vem do token, não do request. A resposta inclui `usuarioId`,
mas não serializa a entidade completa.

## Segurança e configuração

`SecurityConfig` desabilita CSRF para a API, usa sessão stateless, libera
cadastro/login e exige autenticação nas demais rotas. `JwtAuthenticationFilter`
valida tokens Bearer; senhas são codificadas com BCrypt. A role `ROLES_USUARIO`
é atribuída no cadastro, mas a role administrativa ainda não tem autorização
ou fluxo de administração associado.

**Configuração pendente importante:** `TokenProvider` exige `jwt.JWT_KEY`, mas
essa chave não está definida em `application.yaml`. Ela precisa ser fornecida
como configuração externa segura antes de iniciar a aplicação. Nunca a inclua
no front-end ou no repositório.

O YAML aponta para PostgreSQL local, usa `ddl-auto: update` e deixa
`show-sql: true`. Credenciais de banco podem vir de variáveis de ambiente.

## Erros e testes

`GlobalExceptionHandler` traduz erros para status HTTP, mas o corpo é texto
simples, não um formato JSON padronizado. Entre os status usados estão `400`
para validação, `401` para não autenticado/senha incorreta, `403` para acesso
negado, `404` para registro ausente e `409` para e-mail duplicado.

Há testes em `src/test/java` para:

- retorno seguro das consultas de despesa;
- identificação do usuário autenticado e resposta de perfil sem senha;
- listagem, total e restrição de propriedade das receitas.

Na última execução direcionada, os 5 testes existentes passaram. Rode a suíte
completa pelo Maven Wrapper no Windows:

```powershell
.\mvnw.cmd test
```

## Prioridades que ainda faltam

| Prioridade | Melhoria | Motivo |
|---|---|---|
| **P0 — inicialização/segurança** | Definir `jwt.JWT_KEY` externamente, com tamanho e rotação adequados; falhar claramente se ausente ou fraca | O token depende dessa chave e ela não está no YAML |
| **P1 — integridade de conta** | Definir estratégia para exclusão de usuário com despesas/receitas relacionadas (desativação, arquivamento ou exclusão controlada) | As relações não declaram cascata; a exclusão pode falhar por chave estrangeira |
| **P1 — sessão** | Após mudança de e-mail, renovar o JWT ou fornecer fluxo de reautenticação | O e-mail é o subject do token e o identificador carregado pelo filtro |
| **P1 — testes** | Ampliar testes para autenticação/filtro JWT, ownership em cada endpoint, CRUD completo, cálculo de totais, validação e exceções | Os testes atuais são poucos e não exercitam o fluxo HTTP completo nem banco |
| **P1 — ambiente de produção** | Trocar `ddl-auto: update` por migrações Flyway/Liquibase; desligar `show-sql`; parametrizar host/porta e perfis de ambiente | Evita alteração implícita de schema e configuração local em produção |
| **P2 — contrato REST** | Revisar `202 Accepted` em operações síncronas e DELETE de despesa via corpo | Códigos e formato de remoção ainda são inconsistentes |
| **P2 — erros** | Retornar esquema JSON uniforme com código, mensagem e detalhes de validação | Hoje clientes precisam tratar texto simples e mensagens variadas |
| **P2 — autorização/roles** | Decidir se `ROLES_ADMIN` será usado; aplicar regras por role ou remover configuração não utilizada | Roles existem, mas não há fluxo administrativo nem autorização por autoridade |
| **P2 — modelo financeiro** | Definir precisão/escala monetária e restrições de nulidade no banco; decidir regras para edição manual do status `PAGO` | Validação hoje é principalmente no DTO e o domínio não define tudo no schema |
| **P3 — produto** | Implementar orçamento, paginação/filtros por período/categoria e resumo consolidado | Esses recursos não fazem parte da API atual |

## Fluxo recomendado para o front-end

1. Cadastrar ou fazer login em `/usuarios`.
2. Guardar o token de forma apropriada e enviá-lo como Bearer nas rotas
   protegidas.
3. Após login, chamar `GET /usuarios/me` e usar o `id` retornado para as rotas
   atuais de listagem e total de despesas/receitas.
4. Tratar `401` limpando a sessão e `403` como acesso negado.

O front-end ainda não está implementado neste repositório.

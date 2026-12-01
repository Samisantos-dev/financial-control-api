# Sistema de Controle Financeiro

API REST para controle financeiro pessoal desenvolvida com Java e Spring Boot. O projeto permite cadastrar usuários e registrar receitas e despesas associadas a cada usuário.

## Objetivo

O projeto demonstra a implementação de uma API em camadas com Spring Boot, persistência por JPA/Hibernate, validação de dados, mapeamento DTO/entidade e tratamento centralizado de erros. Neste estado do repositório, as funcionalidades estão parcialmente implementadas e ainda não constituem um sistema seguro de autenticação.

## Funcionalidades implementadas

- Cadastro, atualização, consulta e exclusão de usuários.
- Login por e-mail e senha, com comparação direta da senha armazenada.
- Cadastro e atualização de receitas vinculadas a um usuário.
- Cadastro, atualização, remoção e consulta de despesas.
- Listagem de despesas de um usuário.
- Cálculo do total de despesas de um usuário.
- Atualização automática do status de uma despesa entre `PENDENTE`, `PAGO` e `ATRASADO`.
- Validação dos campos recebidos nos DTOs.
- Respostas de erros centralizadas por `GlobalExceptionHandler`.

## Tecnologias

| Tecnologia | Versão/uso |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Spring Web MVC | API REST |
| Spring Data JPA | Persistência e repositories |
| Hibernate/Jakarta Persistence | Mapeamento objeto-relacional |
| Jakarta Validation | Validação dos DTOs |
| PostgreSQL | Banco de dados relacional |
| Maven | Gerenciamento de dependências e build |
| Lombok | Getters, setters e construtores |
| Spring Security | Dependência presente; configuração atual vazia |
| JUnit 5 e Spring Boot Test | Testes automatizados |
| Kotlin Maven Plugin | Configurado no projeto, sem código Kotlin identificado |

## Arquitetura

A aplicação segue uma organização em camadas:

```text
HTTP -> Controller -> Service -> Repository -> PostgreSQL
                 |         |
                 DTO     Regras de negócio
                 |
               Mapper <-> Entity/Model
```

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe requisições HTTP e delega operações aos serviços. |
| `service` | Implementa regras de negócio e validações adicionais. |
| `repository` | Realiza operações de banco por meio de Spring Data JPA. |
| `model` | Contém as entidades JPA persistidas. |
| `dto` | Define os dados de entrada e saída da API. |
| `mapper` | Converte DTOs em entidades e entidades em respostas. |
| `exception` | Define exceções específicas e o tratamento global de erros. |
| `enums` | Define categorias, formas e status de pagamento. |

Estrutura resumida:

```text
src/main/java/com/example/sistemacontrolefinanceiro/
├── config/
├── controller/
├── dto/
├── entity/
├── enums/
├── exception/
├── mapper/
├── model/
├── repository/
└── service/
```

## Entidades e relacionamentos

### Usuario

Representada pela entidade `Usuario`.

| Campo | Tipo | Persistência/validação |
|---|---|---|
| `id` | `Long` | Chave primária gerada por `IDENTITY` |
| `nome` | `String` | `@NotBlank` na entidade |
| `email` | `String` | `@NotBlank` e `@Email` na entidade |
| `senha` | `String` | `@NotBlank`; atualmente armazenada em texto puro |

### Receita

Representada pela entidade `Receita`.

| Campo | Tipo |
|---|---|
| `id` | `Long` |
| `valor` | `BigDecimal` |
| `descricao` | `String` |
| `data` | `LocalDate` |
| `usuario` | `Usuario` |

`Receita` possui relação `@ManyToOne` com `Usuario`, usando a coluna `usuario_id`.

### Despesa

Representada pela entidade `Despesa`.

| Campo | Tipo |
|---|---|
| `id` | `Long` |
| `valor` | `BigDecimal` |
| `descricao` | `String` |
| `data` | `LocalDate` |
| `dataVencimento` | `LocalDate` |
| `categoriaEnum` | `CategoriaEnum` |
| `formaPagamentoEnum` | `FormaPagamentoEnum` |
| `statusPagamentoEnum` | `StatusPagamentoEnum` |
| `usuario` | `Usuario` |

`Despesa` possui relação `@ManyToOne` com `Usuario`, usando a coluna `usuario_id`. Os três campos enum têm persistência como texto por `@Enumerated(EnumType.STRING)`.

### Enums

| Enum | Valores |
|---|---|
| `CategoriaEnum` | `ALIMENTACAO`, `TRANSPORTE`, `SAUDE`, `EDUCACAO`, `LAZER`, `MORADIA` |
| `FormaPagamentoEnum` | `PIX`, `CARTAO_DEBITO`, `CARTAO_CREDITO` |
| `StatusPagamentoEnum` | `PENDENTE`, `PAGO`, `ATRASADO` |

Existe também `RolesEntity`, mas ela não possui repository ou relacionamento configurado com `Usuario` e não é usada pelos fluxos atuais da API.

## Endpoints da API

A aplicação não possui um prefixo global. A porta HTTP padrão do Spring Boot é usada quando não há configuração alternativa.

### Usuários

Base: `/usuarios`

| Método | Rota | Dados da requisição | Resposta |
|---|---|---|---|
| `POST` | `/usuarios/cadastrar` | `UsuarioRequestDTO` com `nome`, `email` e `senha` | `UsuarioResponseDTO` |
| `PUT` | `/usuarios/atualizar/{id}` | `{id}` na rota e `UsuarioRequestDTO` com `nome`, `email` e `senha` | `UsuarioResponseDTO` |
| `POST` | `/usuarios/login` | `UsuarioRequestDTO` com `email` e `senha` | `UsuarioResponseDTO` |
| `GET` | `/usuarios/{id}` | `{id}` na rota | `UsuarioResponseDTO` |
| `DELETE` | `/usuarios/deletar/{id}` | `{id}` na rota | Corpo vazio |

Exemplo de cadastro:

```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "senha": "senha123"
}
```

Resposta:

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "email": "maria@example.com"
}
```

Exemplo de login:

```json
{
  "email": "maria@example.com",
  "senha": "senha123"
}
```

### Receitas

As rotas possuem os aliases `/receita` e `/receitas`.

| Método | Rota | Dados da requisição | Resposta |
|---|---|---|---|
| `POST` | `/receita/salvar` ou `/receitas/salvar` | `ReceitaRequestDTO` | `ReceitaResponseDTO` |
| `PUT` | `/receita/atualizar/{id}` ou `/receitas/atualizar/{id}` | `{id}` na rota e `ReceitaRequestDTO` | `ReceitaResponseDTO` |

Exemplo de receita:

```json
{
  "descricao": "Salário",
  "valor": 2500.00,
  "data": "2026-11-27",
  "usuarioId": 1
}
```

Resposta:

```json
{
  "id": 10,
  "descricao": "Salário",
  "valor": 2500.00,
  "data": "2026-11-27",
  "usuarioId": 1
}
```

Na atualização, o usuário informado deve corresponder ao usuário associado à receita existente.

Não há endpoints implementados para listar todas as receitas ou removê-las.

### Despesas

Base: `/Despesas`

O prefixo atual começa com letra maiúscula e deve ser utilizado exatamente como declarado.

| Método | Rota | Dados da requisição | Resposta |
|---|---|---|---|
| `POST` | `/Despesas/salvar` | `DespesaRequestDTO` | `DespesaResponseDTO` |
| `PUT` | `/Despesas/atualizar/{id}` | `{id}` na rota e `DespesaRequestDTO` | `DespesaResponseDTO` |
| `GET` | `/Despesas/usuarios/{usuarioId}/` | `{usuarioId}` na rota | Lista de entidades `Despesa` |
| `GET` | `/Despesas/usuarios/{usuarioId}/total` | `{usuarioId}` na rota | `BigDecimal` |
| `GET` | `/Despesas/despesas/{id}` | `{id}` na rota | Entidade `Despesa` |
| `DELETE` | `/Despesas/remover` | Entidade `Despesa` no corpo, incluindo `id` | Corpo vazio |

Exemplo de despesa:

```json
{
  "valor": 45.90,
  "descricao": "Almoço",
  "data": "2026-11-12",
  "dataVencimento": "2026-11-20",
  "categoriaEnum": "ALIMENTACAO",
  "formaPagamentoEnum": "PIX",
  "statusPagamentoEnum": "PENDENTE",
  "usuarioId": 1
}
```

Resposta de criação ou atualização:

```json
{
  "valor": 45.90,
  "descricao": "Almoço",
  "data": "2026-11-12",
  "dataVencimento": "2026-11-20",
  "categoriaEnum": "ALIMENTACAO",
  "formaPagamentoEnum": "PIX",
  "statusPagamentoEnum": "PENDENTE",
  "id": 15
}
```

Exemplo de corpo para remover uma despesa:

```json
{
  "id": 15
}
```

## Validações e regras de negócio

### Usuário

- Cadastro e atualização exigem `nome`, `email` e `senha`.
- `email` deve ter formato válido.
- `senha` deve ter pelo menos 8 caracteres.
- O cadastro impede e-mails duplicados.
- Atualização e consulta exigem que o ID exista.
- Login retorna erro quando o usuário ou a senha não correspondem.

### Receita

- `descricao` não pode estar vazia.
- `valor` não pode ser nulo e deve ser positivo.
- `data` e `usuarioId` são obrigatórios.
- O usuário precisa existir ao salvar uma receita.
- Na atualização, o usuário informado precisa ser o mesmo associado à receita existente.

### Despesa

- `valor` deve ser maior que zero.
- `descricao` não pode estar vazia.
- `data`, `dataVencimento`, `categoriaEnum`, `formaPagamentoEnum` e `usuarioId` são obrigatórios.
- `statusPagamentoEnum` é opcional no request.
- O usuário precisa existir ao salvar, atualizar ou listar despesas.
- Quando o vencimento já passou, o status calculado é `ATRASADO`.
- Quando o vencimento é hoje ou futuro, o status calculado é `PENDENTE`.
- `PAGO` é preservado durante o processamento.
- A consulta, listagem e salvamento recalculam o status sempre que aplicável.

## Tratamento de erros

Os erros são respondidos como texto simples pelo `GlobalExceptionHandler`.

| Situação | Status HTTP |
|---|---|
| Dados inválidos de Bean Validation | `400 Bad Request` |
| ID inexistente | `400 Bad Request` |
| Senha incorreta | `401 Unauthorized` |
| Usuário inexistente | `404 Not Found` |
| Despesa inexistente | `404 Not Found` |
| Receita inexistente em operação de atualização/listagem | `404 Not Found` |
| E-mail já cadastrado | `409 Conflict` |

Erros gerados por `ResponseStatusException` são convertidos para o status e a mensagem configurados na exceção.

As exceções personalizadas também possuem mensagens internas próprias que podem substituir o texto recebido no construtor.

## Segurança

Não há autenticação ou autorização efetiva implementada. `SecurityConfig` contém apenas a anotação `@Configuration`.

O login atual compara diretamente a senha enviada com a senha persistida no banco. Não utiliza token JWT, sessão, OAuth2, criptografia de senha ou controle de acesso por perfil.

`RolesEntity` implementa `GrantedAuthority`, mas não está integrada aos usuários nem ao Spring Security.

## Banco de dados

O projeto utiliza PostgreSQL e Spring Data JPA. A configuração está em `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/${DB_NAME:financeiro}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:sua_senha_aqui}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

O Hibernate está configurado com `ddl-auto=update`, portanto tenta atualizar o schema ao iniciar. A geração inicial das tabelas não é fornecida por scripts Flyway ou Liquibase neste repositório.

## Como executar localmente

### Pré-requisitos

- JDK 21.
- PostgreSQL em execução.
- Maven, opcionalmente pelo Maven Wrapper incluído no projeto.
- Git.

### Configurar o banco

Crie no PostgreSQL o banco informado em `DB_NAME` ou use o banco padrão `financeiro`.

Em PowerShell, as variáveis podem ser informadas antes da execução:

```powershell
$env:DB_NAME="financeiro"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha"
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
export DB_NAME=financeiro
export DB_USERNAME=postgres
export DB_PASSWORD=sua_senha
./mvnw spring-boot:run
```

Não coloque credenciais reais no repositório. Os placeholders acima são apenas ilustrativos.

Por padrão, o Spring Boot inicia na porta `8080` salvo configuração externa no ambiente.

## Testes automatizados

Os testes estão em `src/test/java` e cobrem principalmente os fluxos de usuário, validação, tratamento de exceções e atualização de receitas.

Principais classes:

- `SistemacontrolefinanceiroApplicationTests`: carregamento do contexto Spring.
- `UsuarioControllerTest`: delegação do controller para service e mapper.
- `UsuarioControllerRequestTest`: testes MockMvc dos endpoints de usuário e validações.
- `GlobalExceptionHandlerTest`: validação de senha e resposta `400 Bad Request`.
- `ReceitaServiceTest`: atualização de receita, restrição por usuário e receita inexistente.

Não foram encontrados testes específicos para `DespesaController`, `DespesaService`, `ReceitaController`, repositórios ou mappers.

Executar a suíte no Windows:

```powershell
.\mvnw.cmd test
```

Executar no Linux/macOS:

```bash
./mvnw test
```

## Melhorias futuras identificadas no estado atual

Estas são sugestões derivadas das limitações verificadas no código, não funcionalidades já implementadas:

- Implementar autenticação real, criptografia de senhas e controle de acesso.
- Padronizar prefixos e capitalização das rotas.
- Fazer todos os controllers retornar DTOs consistentes em vez de entidades.
- Criar endpoints de listagem e remoção de receitas.
- Adicionar testes para despesas, receitas, repositórios e mappers.
- Remover ou integrar `RolesEntity`.
- Padronizar códigos HTTP de criação para `201 Created`.
- Adicionar migrações de banco com Flyway ou Liquibase.

# Sistema de Organização de Informações de Saúde Pessoal na Maturidade

API REST para que pessoas idosas organizem suas informações de saúde com a ajuda de familiares autorizados, sob consentimento explícito e revogável.

Trabalho de Conclusão de Curso — Engenharia de Computação, Pontifícia Universidade Católica de Goiás.

**Autor:** Vitor Hugo Franco Lopes Azevedo
**Orientador:** Prof. Roussian de Ramos Alves Gaioso

---

## O problema

Informações de saúde de pessoas idosas costumam ficar dispersas entre receituários em papel, anotações soltas e a memória do próprio titular. Isso compromete o acompanhamento dos tratamentos e cria risco concreto em consultas e emergências.

Este sistema centraliza esses registros e permite que a pessoa idosa decida, caso a caso, com quem compartilhá-los — podendo revogar o acesso a qualquer momento. Como nem toda pessoa idosa tem familiaridade com a tecnologia, o familiar autorizado pode cadastrar e manter as informações por ela, com as mesmas permissões, enquanto o vínculo estiver ativo.

## Funcionalidades

**Informações de saúde** (operações completas de cadastro, consulta, edição e exclusão, feitas pela pessoa idosa ou pelo familiar autorizado com vínculo ativo)

- Medicamentos em uso, com dosagem, frequência, via de administração e período
- Alergias, classificadas por tipo e gravidade
- Contatos médicos, com especialidade, CRM e local de atendimento
- Histórico de consultas, com diagnóstico e prescrição
- Observações pessoais, classificadas por categoria

**Compartilhamento controlado**

- A pessoa idosa gera um código de convite, válido por prazo determinado e de uso único
- O código é transmitido pelo canal que ela escolher, fora do sistema
- O familiar aceita o convite a partir da própria conta autenticada
- Com o vínculo ativo, o familiar cadastra, consulta, edita e exclui as informações de saúde da pessoa idosa, com as mesmas permissões dela
- Cada registro guarda quem o cadastrou e quem o alterou por último, com data e hora
- Convidar e revogar continuam exclusivos da pessoa idosa
- A pessoa idosa revoga o vínculo a qualquer momento, com efeito imediato

**Segurança**

- Senhas armazenadas com hash BCrypt — a senha em texto claro nunca é persistida
- Autenticação sem estado por token JWT assinado
- Isolamento por titularidade: a pessoa idosa acessa apenas os próprios registros, e o familiar, apenas os da pessoa idosa com quem tem vínculo ativo
- Diferenciação de permissões por perfil (pessoa idosa / familiar autorizado)

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework | Spring Boot 4.1 |
| Segurança | Spring Security + JWT (jjwt) + BCrypt |
| Persistência | Spring Data JPA / Hibernate |
| Banco | MySQL 8.0 |
| Documentação | springdoc-openapi 3.1.1 (Swagger UI) |
| Build | Maven (com Maven Wrapper) |

## Arquitetura

Arquitetura em camadas com organização de pacotes por funcionalidade (*package by feature*). Cada pacote de domínio reúne entidade, repositório, serviço, controlador e objetos de transferência de dados. Os cinco pacotes de informações de saúde têm dois controladores cada: um para as rotas da própria pessoa idosa e outro para as rotas do familiar autorizado, ambos usando o mesmo serviço.

```
br.com.pucgo.saudematuridade
├── usuario/            cadastro de contas e perfis de acesso
├── auth/               autenticação, emissão e validação de tokens JWT
├── medicamento/        medicamentos em uso
├── alergia/            alergias, com tipo e gravidade
├── consulta/           histórico de consultas médicas
├── contatomedico/      contatos de profissionais e serviços de saúde
├── observacaopessoal/  observações pessoais por categoria
├── informacaosaude/    superclasse das informações de saúde (titular e autoria) e identificação do titular
├── convite/            geração e ciclo de vida dos convites
├── vinculo/            consolidação, consulta e revogação de vínculos
├── exception/          exceções de domínio e tratamento centralizado de erros
└── config/             cadeia de segurança e configuração do OpenAPI
```

O fluxo de cada requisição percorre **Controller → Service → Repository**. Nas informações de saúde, o controlador primeiro identifica o titular dos dados pelo `TitularService`: na rota própria, é a pessoa idosa autenticada; na rota do familiar, é a pessoa idosa indicada no caminho, desde que haja vínculo ativo. As regras de negócio concentram-se na camada de serviço; os controladores não as contêm. A exceção é o login, em que o `AuthController` delega a verificação ao `AuthenticationManager` do Spring Security e consulta diretamente o repositório para montar a resposta.

## Como executar

### Pré-requisitos

- JDK 21 ou superior
- MySQL Server 8.0 em execução
- Maven não é necessário: o projeto inclui o Maven Wrapper

### 1. Criar o banco

O banco precisa existir e estar vazio. As tabelas são criadas automaticamente na primeira execução.

```sql
CREATE DATABASE saude_maturidade;
```

### 2. Configurar o acesso

As credenciais do banco e a chave de assinatura dos tokens ficam em `src/main/resources/application.properties`, arquivo que **não é versionado**. O repositório traz apenas o modelo `application.properties.example`. Copie o modelo e preencha os dois valores:

```bash
# dentro de saude-maturidade/ — Linux / macOS
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Windows
copy src\main\resources\application.properties.example src\main\resources\application.properties
```

```properties
spring.datasource.password=SUA_SENHA_DO_MYSQL
jwt.secret=TROQUE_POR_UMA_CHAVE_ALEATORIA_COM_PELO_MENOS_32_CARACTERES
```

A chave do JWT precisa ter pelo menos 32 caracteres (256 bits), exigência do algoritmo HS256. O usuário e o endereço do banco já vêm preenchidos para um MySQL local (`root`, `localhost:3306/saude_maturidade`).

> Se a senha do seu MySQL contiver `@`, `:` ou `/`, altere-a ou use codificação percentual — esses caracteres quebram a URL JDBC.

### 3. Executar

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

### 4. Abrir a documentação

```
http://localhost:8080/swagger-ui.html
```

Todos os endpoints podem ser exercitados pela própria interface, sem necessidade de cliente HTTP adicional.

## Usando a API

Todos os recursos são publicados sob o prefixo `/api`.

### Primeiros passos

1. **Cadastre dois usuários** em `POST /api/usuarios/registro` — um com perfil `PESSOA_IDOSA` e outro com `FAMILIAR_AUTORIZADO`.
2. **Autentique-se** em `POST /api/auth/login`. A resposta traz o token.
3. **Autorize as requisições**: no Swagger UI, clique em **Authorize** e cole o token. Em clientes HTTP, envie o cabeçalho `Authorization: Bearer <token>`.

### Principais endpoints

| Método | Caminho | Quem usa |
|---|---|---|
| `POST` | `/api/usuarios/registro` | — |
| `POST` | `/api/auth/login` | — |
| `POST` `GET` `PUT` `DELETE` | `/api/medicamentos` | Pessoa idosa (apenas os próprios registros) |
| `POST` `GET` `PUT` `DELETE` | `/api/alergias` | Pessoa idosa (apenas os próprios registros) |
| `POST` `GET` `PUT` `DELETE` | `/api/consultas` | Pessoa idosa (apenas os próprios registros) |
| `POST` `GET` `PUT` `DELETE` | `/api/contatos-medicos` | Pessoa idosa (apenas os próprios registros) |
| `POST` `GET` `PUT` `DELETE` | `/api/observacoes` | Pessoa idosa (apenas os próprios registros) |
| `POST` `GET` | `/api/convites` | Pessoa idosa |
| `POST` | `/api/vinculos/aceitar` | Familiar autorizado |
| `GET` | `/api/vinculos/meus-familiares` | Pessoa idosa |
| `GET` | `/api/vinculos/meus-idosos` | Familiar autorizado |
| `DELETE` | `/api/vinculos/{id}` | Pessoa idosa |
| `POST` `GET` `PUT` `DELETE` | `/api/familiar/idosos/{idosoId}/{recurso}` | Familiar autorizado com vínculo ativo |

`{recurso}` corresponde a `medicamentos`, `alergias`, `consultas`, `contatos-medicos` ou `observacoes`. As rotas do familiar aceitam as mesmas operações e o mesmo corpo das rotas da pessoa idosa, inclusive `/{id}` para consultar, editar e excluir um registro. As respostas trazem o bloco `autoria`, com quem cadastrou e quem alterou por último. O convite vale 7 dias e o código tem 8 caracteres, sem letras e números que se confundem (O/0, I/1).

### Códigos de resposta

| Código | Quando ocorre |
|---|---|
| `200` | Consulta, listagem, atualização ou autenticação bem-sucedida |
| `201` | Registro criado, convite gerado ou vínculo consolidado |
| `204` | Exclusão concluída ou vínculo revogado |
| `400` | Violação de regra de negócio, dado inválido, convite já utilizado ou expirado, operação incompatível com o perfil, ou credenciais inválidas no login |
| `403` | Familiar sem vínculo ativo com a pessoa idosa; familiar usando as rotas próprias da pessoa idosa, ou pessoa idosa usando as rotas do familiar; requisição sem token ou com token inválido ou expirado (neste caso a resposta vem do Spring Security, sem corpo) |
| `404` | Registro inexistente, código de convite inválido, ou registro de outro titular |

> O retorno `404` para registros de outro titular é intencional: responder `403` confirmaria que o recurso existe, permitindo inferir a existência de dados alheios.
>
> No login, e-mail não cadastrado e senha incorreta recebem a mesma resposta (`400`, "E-mail ou senha inválidos"), para não revelar quais contas existem.

## Testes

A versão atual foi verificada por **dezesseis casos de teste funcionais**, derivados dos casos de uso especificados — ao menos dois por caso de uso, cobrindo o fluxo principal e os fluxos de exceção. Os resultados estão registrados no Capítulo 5 da monografia.

Os casos da escrita compartilhada do familiar (CT13 a CT16) podem ser repetidos pela coleção `saude-maturidade/postman/escrita-compartilhada-familiar.postman_collection.json`: importe no Postman e rode a coleção inteira com a API em execução.

A execução é manual, via Swagger UI e Postman. A construção de uma suíte automatizada com JUnit e MockMvc está entre os trabalhos futuros.

## Escopo desta versão

**Implementado:** backend completo, com autenticação, as cinco categorias de informações de saúde, o mecanismo de convite e vínculo, a revogação, o isolamento de dados por titular e a documentação automática da API.

**Trabalho futuro:** interface gráfica em React Native, avaliação com usuários reais, testes automatizados, implantação com HTTPS e versionamento de esquema via Flyway, lembretes ativos de medicação e exportação de resumo imprimível.

## Conformidade com a LGPD

Informações de saúde são dados pessoais sensíveis (Lei nº 13.709/2018). O sistema implementa:

- **Consentimento** — nenhum acesso é estabelecido unilateralmente; o familiar precisa aceitar o convite a partir da própria conta
- **Revogação** — a pessoa idosa interrompe o acesso a qualquer momento, com efeito na requisição seguinte
- **Autodeterminação informativa** — só a pessoa idosa convida e revoga; o familiar opera sobre os dados apenas enquanto ela mantiver o vínculo ativo
- **Responsabilização** — cada registro de saúde guarda quem o cadastrou e quem o alterou por último; o vínculo revogado é preservado com as datas de concessão e retirada, mantendo rastreável o consentimento que existiu

## Licença

Trabalho acadêmico desenvolvido para fins de avaliação na Pontifícia Universidade Católica de Goiás.

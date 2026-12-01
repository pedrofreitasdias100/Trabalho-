# Clin+

Sistema de gestão de clínica com sete microsserviços de negócio, API Gateway e servidor Eureka. Os sete serviços de negócio compartilham um banco PostgreSQL 16, persistido em volume Docker. Gateway e Eureka são aplicações independentes.

## Tecnologias

- Java 21, Spring Boot 3.3.4 e Spring Cloud 2023.0.3.
- PostgreSQL 16 com esquema relacional, chaves estrangeiras e gatilhos.
- Gradle 8.14.2; o serviço de usuários também possui configuração Maven 3.9.9.
- Spring Security com JWT HS256 e senhas BCrypt.
- Docker Compose, Eureka e Spring Cloud Gateway MVC.

## Execução

Requisitos: Docker Desktop com motor Linux e WSL 2 habilitados no Windows. O Java utilizado pela aplicação está nas imagens Docker.

No PowerShell, a partir da raiz:

```powershell
powershell -ExecutionPolicy Bypass -File .\iniciar.ps1
```

O script cria o `.env` quando necessário, gera a chave JWT e as senhas iniciais da aplicação e do PostgreSQL, valida a configuração, compila as imagens e aguarda os healthchecks.

Para execução manual, copiar `.env.example` para `.env`, configurar `JWT_SECRET`, `DEMO_ADMIN_PASSWORD` e `POSTGRES_PASSWORD` e executar:

```console
docker compose config --quiet
docker compose --parallel 2 build
docker compose up -d --wait --wait-timeout 300
docker compose ps
```

| Acesso | Endereço |
| --- | --- |
| API Gateway | [localhost:8080](http://localhost:8080) |
| Saúde da Gateway | [GET /actuator/health](http://localhost:8080/actuator/health) |
| Eureka | [localhost:8761](http://localhost:8761) |
| PostgreSQL | `localhost:5433`, banco `clinica_db`, usuário `clinica` |

As portas 8081–8087 ficam restritas à rede interna do Compose. Gateway, Eureka e PostgreSQL são publicados somente em `127.0.0.1`.

## Autenticação

Endpoint: `POST /api/auth/login`.

Corpo: `application/x-www-form-urlencoded`, com os campos `email` e `senha`.

As credenciais iniciais estão nas variáveis `DEMO_ADMIN_EMAIL` e `DEMO_ADMIN_PASSWORD` do `.env`. O token retornado deve ser enviado no cabeçalho `Authorization: Bearer <token>`.

Com `APP_DEMO_ENABLED=true`, o serviço de usuários inicializa os perfis ADMINISTRADOR, USUARIO e COLABORADOR e cria o administrador caso o email ainda não exista. Alterar `DEMO_ADMIN_PASSWORD` não redefine a senha de uma conta existente. A alteração de senha utiliza `PUT /api/usuario/{id}` com autorização de administrador.

Os serviços compartilham `JWT_SECRET`, interpretada como bytes UTF-8, e validam assinatura HS256, emissor `clinica-backend` e validade. O perfil é informado na claim `perfilNome`. A validade padrão é de 60 minutos. Alterar a chave exige recriar os serviços e invalida os tokens anteriores.

O serviço de usuários consulta o status atual da conta ao autenticar suas rotas. Os demais serviços validam o JWT localmente; a inativação de uma conta não revoga imediatamente seus tokens nesses serviços.

## Serviços e rotas

| Módulo | Registro no Eureka | Porta | Rotas |
| --- | --- | --- | --- |
| clinica-eureka-server | — | 8761 | Registro e descoberta |
| clinica-gateway | clinica-gateway | 8080 | Roteamento e auditoria |
| clinica-usuario-service | usuario-service | 8081 | `/api/auth/**`, `/api/usuario/**` |
| clinica-paciente-service | paciente-service | 8082 | `/api/pacientes/**`, `/api/prontuarios/**` |
| clinica-atendimento-service | atendimento-service | 8083 | `/api/agendamentos/**`, `/api/atendimentos/**` |
| clinica-farmacia-service | farmacia-service | 8084 | `/api/medicamentos/**` |
| clinica-auditoria-service | auditoria-service | 8085 | `/api/auditorias/**` |
| clinica-relatorio-service | relatorio-service | 8086 | `/api/relatorios/**` |
| clinica-colaboradores-service | colaboradores-service | 8087 | `/api/colaboradores/**` |

O endpoint `GET /actuator/health` é público e utilizado pelos healthchecks. Os endpoints Actuator habilitados são `health` e `info`.

## Banco compartilhado

Todos os serviços de negócio utilizam `jdbc:postgresql://db:5432/clinica_db`. O Compose define as mesmas credenciais de banco para os sete serviços. A senha do banco está em `POSTGRES_PASSWORD`; as credenciais da aplicação permanecem em `DEMO_ADMIN_EMAIL` e `DEMO_ADMIN_PASSWORD`.

O diretório `bd/sql` inicializa o volume vazio. `01-clinica.sql` define as 27 tabelas do modelo clínico; `02-servicos.sql` acrescenta a tabela de relatórios e os campos de compatibilidade dos contratos da API. O Hibernate utiliza `ddl-auto=validate` e não cria tabelas em execução.

A Gateway responde 503 quando não encontra uma instância do serviço ou não consegue conectar-se a ela. Não há repetição automática de gravações.

Os MS continuam em contêineres e processos separados. A indisponibilidade de um MS afeta as chamadas que dependem dele. O PostgreSQL é uma dependência comum: sua queda impede o acesso aos dados por todos os serviços. Os healthchecks e os clientes de conexão voltam a operar quando o banco é restaurado.

O banco PostgreSQL utiliza um volume novo. Dados dos volumes H2 de instalações anteriores não são importados automaticamente; esses volumes não são apagados pelo roteiro de inicialização.

## Fluxos de negócio

- **Pacientes:** o gatilho do banco cria um prontuário após o cadastro. A inativação do paciente também inativa o prontuário.
- **Atendimento:** o agendamento valida paciente e colaborador pelo Eureka. A recepção consulta o prontuário, cria o atendimento e altera o agendamento para RECEPCIONADO. O encerramento finaliza o atendimento e o agendamento vinculado.
- **Colaboradores:** cadastro profissional separado da autenticação, com vínculo opcional ao usuário. O vínculo é único e validado no banco. O cadastro informa CPF, email, telefone, horário, carga horária, função e setor da clínica. `GET /api/colaboradores/catalogos` fornece clínicas, setores, funções e especialidades.
- **Farmácia:** cadastro de medicamentos, entrada e saída de estoque, consulta de estoque baixo e inativação. Movimentações utilizam transação e bloqueio pessimista. O saldo fica em `estoque` e é alterado pelo gatilho de `movimentacao_estoque`. A saída autorizada pela API cria uma solicitação aprovada e registra sua entrega na mesma transação.
- **Relatórios:** consulta aos serviços pelo Eureka com encaminhamento do JWT. Os tipos disponíveis são pacientes, atendimentos, medicamentos e colaboradores. Os filtros `inicio` e `fim` aplicam-se a pacientes e atendimentos. O total representa quantidade de registros.
- **Auditoria:** a Gateway registra POST, PUT, PATCH e DELETE concluídos nos serviços de negócio. O registro utiliza a identidade do JWT e contém serviço, método, caminho, entidade e ID. Login e operações na própria Auditoria não geram registros recursivos.

### Indisponibilidade da Auditoria

Uma operação de negócio confirmada mantém sua resposta. O cabeçalho `X-Auditoria-Status` informa `registrada` ou `falha`. Falhas também são registradas no log da Gateway. A implementação não utiliza transação distribuída ou fila persistente de reenvio. Chamadas internas diretas não passam pelo filtro de auditoria da Gateway.

### Permissões

| Operação | ADMINISTRADOR | USUARIO | COLABORADOR |
| --- | --- | --- | --- |
| Administrar usuários e colaboradores | Sim | Não | Não |
| Consultar cadastros, agenda, atendimento e estoque | Sim | Sim | Sim |
| Gerenciar pacientes, agendar e recepcionar | Sim | Sim | Não |
| Registrar, editar e encerrar atendimento clínico | Sim | Não | Sim |
| Alterar estoque | Sim | Não | Sim |
| Consultar relatórios e auditorias | Sim | Não | Não |

### Campos de cadastro

- **Colaborador:** `nome`, `cargo`, `cpf`, `email`, `telefone`, `horarioTrabalho` e `cargaHorariaSemanal`; `usuarioId`, `especialidade`, `clinicaId` e `setorId` são opcionais. Clínica e setor podem ser resolvidos pelo usuário autenticado e pelos catálogos.
- **Paciente:** `nomeCompleto`, `cpf`, `dataNascimento`, `telefone` e `medicoId`; clínica e especialidade são resolvidas ou informadas por `clinicaId` e `especialidadeId`.
- **Medicamento:** `nome`, `dosagem`, `estoqueMinimo`, `validade` e `formaArmazenamento` (`AMBIENTE` ou `REFRIGERACAO`). `dataAquisicao` assume a data de cadastro quando omitida.

## Postman

Coleção: `postman/clinica-integrada.postman_collection.json`.

Configurar `adminEmail` e `adminPassword` e executar **Login administrador**. A coleção armazena o token e os IDs retornados, com requisições para o fluxo clínico, estoque, relatórios e auditorias.

## Testes

Testes Java, com JDK 21 no ambiente de desenvolvimento:

```powershell
.\gradlew.bat verificar --no-daemon
```

Em Linux/macOS: `./gradlew verificar --no-daemon`. Cada Dockerfile também executa os testes durante o build.

Testes de integração, com Python 3 e a aplicação ativa:

```console
python scripts/teste_integracao.py
```

O teste utiliza a biblioteca padrão, cria dados de demonstração e grava os resultados em `logs/resultado-integracao.json`.

Teste operacional de persistência e recuperação:

```console
python scripts/teste_operacao.py
```

Esse teste interrompe temporariamente a aplicação, recria os contêineres preservando os volumes e simula a indisponibilidade da Farmácia, da Auditoria e do PostgreSQL compartilhado. Também confere que os sete serviços apontam para o mesmo banco e valida as tabelas e os dados persistidos. Os resultados ficam em `logs/resultado-operacao.json`.

Os resultados registrados estão em [docs/VALIDACAO.md](docs/VALIDACAO.md).

## Operação e persistência

```console
docker compose logs -f gateway atendimento relatorio auditoria
docker compose restart gateway
docker compose down
```

O volume `postgres-data` persiste após a parada ou recriação dos contêineres. O comando `docker compose down -v` remove o volume e seus dados.

O `.env` contém credenciais locais e não integra o pacote de distribuição. Para implantação externa, são necessários TLS, gestão de segredos, provisionamento de contas e definição da garantia de entrega dos eventos de auditoria.

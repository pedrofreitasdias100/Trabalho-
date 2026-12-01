# PostgreSQL

Banco único `clinica_db`, utilizado pelos sete serviços de negócio.

## Inicialização

O Compose monta `sql/` em `/docker-entrypoint-initdb.d`. A imagem PostgreSQL executa os scripts somente na criação de um volume vazio, na ordem dos nomes:

1. `01-clinica.sql`: tabelas, sequências, chaves, índices, regras de status, catálogos e gatilhos do modelo clínico.
2. `02-servicos.sql`: perfil primário da API de usuários, sincronização com `usuario_perfil`, dosagem do medicamento, metadados de auditoria e tabela `relatorio`.

O esquema contém 28 tabelas. Usuários e dados de demonstração são criados pelo bootstrap da aplicação quando `APP_DEMO_ENABLED=true`. Não há senha de usuário gravada nos scripts SQL.

## Conexão

- Serviços Docker: `jdbc:postgresql://db:5432/clinica_db`.
- Ferramentas no host: `localhost:5433`.
- Usuário: `clinica`.
- Senha: `POSTGRES_PASSWORD` no `.env` da raiz.

```console
docker compose exec db psql -U clinica -d clinica_db
```

## Organização dos dados

| Serviço | Tabelas principais |
| --- | --- |
| Usuários | usuario, perfil, usuario_perfil |
| Colaboradores | colaborador, funcao, especialidade, setor, clinica |
| Pacientes | paciente, paciente_convenio, prontuario |
| Atendimento | agendamento, atendimento, atendimento_medicamento |
| Farmácia | medicamento, estoque, movimentacao_estoque, solicitacao_medicamento |
| Auditoria | log_auditoria |
| Relatórios | relatorio |

Os demais cadastros e tabelas do modelo permanecem disponíveis para extensão dos serviços. A presença de uma tabela não implica a existência de um endpoint HTTP para ela.

## Regras de persistência

- O banco normaliza CPF e CNPJ, verifica formato e restringe duplicidades.
- O cadastro de paciente cria um único prontuário por gatilho.
- Clínica, médico, paciente, setor e agendamento são vinculados por chaves estrangeiras.
- A agenda bloqueia conflitos de horário para médico e paciente.
- Atendimento encerrado exige sintomas, diagnóstico, tratamento e datas coerentes.
- O cadastro de medicamento cria o estoque zerado.
- Movimentações são imutáveis e alteram o saldo uma única vez, sem permitir saldo negativo.
- Saídas exigem solicitação aprovada; a API de saída registra a solicitação e a entrega em uma transação.

## Persistência

O volume Docker `postgres-data` guarda os dados. Reiniciar o banco ou recriar seus contêineres não reaplica o esquema. Alterações futuras em bancos já inicializados devem ser executadas como migrações versionadas, sem reaplicar os scripts iniciais.

Volumes H2 de instalações anteriores são independentes deste banco. A migração de seus dados exige tratamento dos campos obrigatórios e vínculos do modelo PostgreSQL.

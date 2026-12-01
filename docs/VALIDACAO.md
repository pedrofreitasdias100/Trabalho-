# Validação do Clin+

Ambiente: Docker Compose com contêineres Linux e PostgreSQL 16 compartilhado pelos sete serviços de negócio.

Resultado: aprovado.

| Verificação | Resultado |
| --- | --- |
| Build de nove imagens Linux a partir do código-fonte, com testes em cada Dockerfile | Passou |
| Testes Java de autenticação, persistência, domínio, integração HTTP e permissões | 33 passaram |
| Verificações completas pela Gateway | 94 passaram |
| Verificações operacionais e de persistência | 17 passaram |
| Requisições de apoio ao teste operacional | 30 passaram |
| Contêineres saudáveis ao término | 10 de 10 |

## Fluxos testados

- Login real com administrador e perfis de recepção e colaborador; JWT emitido pelo serviço de usuários aceito pelos demais serviços.
- Rejeição de autenticação ausente, senha incorreta, assinatura adulterada, token expirado e emissor incorreto; restrições por perfil.
- Perfis e administrador inicializados em banco vazio; criação de usuários com auditoria e sem exposição do hash de senha no JSON.
- Cadastro de colaborador e bloqueio de vínculo duplicado; paciente com prontuário automático.
- Agendamento consultando cadastros reais pelo Eureka; recepção com prontuário retornado pelo serviço de pacientes; bloqueio de segunda recepção.
- Diagnóstico e encerramento pelo colaborador; bloqueio da recepção nessa operação; finalização do agendamento vinculado.
- Entrada, saída, estoque baixo, quantidade inválida, estoque insuficiente e inativação de medicamento.
- Relatórios de pacientes, atendimentos, medicamentos e colaboradores contados a partir dos serviços reais; validação de tipo e intervalo.
- Auditoria automática na Gateway, com usuário e perfil do JWT original; leitura restrita e bloqueio de exclusão.
- Inativação de paciente e prontuário; bloqueio de agendamento para colaborador inativo; bloqueio de login de usuário inativo.

## Persistência e recuperação

O teste executou `docker compose down` e `up` sem excluir volumes. As listas de IDs de usuários, pacientes, prontuários, colaboradores, agendamentos, atendimentos, medicamentos e relatórios foram preservadas. A quantidade de auditorias também permaneceu igual e o bootstrap não duplicou contas.

Com a Farmácia parada, a geração de relatório retornou indisponibilidade e não persistiu um relatório vazio ou falso. O serviço foi restaurado e voltou a atender requisições.

Com a Auditoria parada, uma entrada de estoque permaneceu confirmada e retornou `X-Auditoria-Status: falha`. Depois de restaurar a Auditoria, uma nova movimentação retornou `registrada`. Essa política evita repetir uma gravação de negócio já confirmada. Não há fila persistente de reenvio nem reprocessamento automático da auditoria perdida nessa simulação.

Com o PostgreSQL parado, a consulta de medicamentos retornou 503. Depois da restauração, o saldo permaneceu correto e os dez contêineres voltaram ao estado saudável. O teste confirmou que os sete serviços utilizam `jdbc:postgresql://db:5432/clinica_db` e que os dados estão nas 28 tabelas do banco único.

## Evidências e reprodução

- `evidencias/resultado-integracao.json`: todas as verificações pela Gateway.
- `evidencias/resultado-operacao.json`: persistência, falhas controladas e recuperação.
- `evidencias/containers.json`: estado dos dez contêineres.
- `verificacao-build.json`: resumo estruturado.
- `../scripts/teste_integracao.py` e `../scripts/teste_operacao.py`: testes reproduzíveis com a biblioteca padrão do Python.

Os testes utilizam dados de demonstração. O pacote de distribuição contém os fontes, configurações e resultados; credenciais, bancos e caches permanecem no ambiente de execução.

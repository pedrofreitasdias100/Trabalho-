# Integração da Auditoria

- Registro no Eureka: `auditoria-service`, porta 8085.
- Rota na Gateway: `/api/auditorias/**`.
- Registro de evento: `POST /api/auditorias`, com usuário autenticado.
- Consulta: `GET /api/auditorias` e `GET /api/auditorias/{id}`, restritos ao administrador.
- Edição e exclusão de eventos são bloqueadas.

A Gateway encaminha o JWT da requisição ao registrar operações concluídas. Usuário e perfil são obtidos do token; IP e data são definidos pelo serviço. O conteúdo do evento inclui serviço, ação, entidade, identificador, detalhes e resultado.

As consultas aceitam filtros por usuário, serviço, ação, entidade e intervalo de datas, com paginação.

A política de indisponibilidade está descrita no [README principal](../README.md).

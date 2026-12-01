# Integração da Farmácia

- Registro no Eureka: `farmacia-service`, porta 8084.
- Rota na Gateway: `/api/medicamentos/**`.
- Autenticação: JWT HS256 com a chave compartilhada `JWT_SECRET`.
- Leitura: ADMINISTRADOR, USUARIO e COLABORADOR.
- Alterações: ADMINISTRADOR e COLABORADOR.
- Relatórios consultam os medicamentos pelo Eureka.
- Operações concluídas pela Gateway geram eventos no serviço de Auditoria.

Endpoints de movimentação: `POST /api/medicamentos/{id}/entrada` e `POST /api/medicamentos/{id}/saida`, com corpo `{"quantidade": 1}`. A quantidade deve ser positiva; saídas exigem medicamento ativo, válido e com estoque suficiente.

Execução e coleção Postman: [README principal](../README.md).

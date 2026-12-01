# Farmácia

Cadastro de medicamentos e movimentações de estoque.

| Configuração | Valor |
| --- | --- |
| Porta | 8084 |
| Nome no Eureka | farmacia-service |
| Rotas | `/api/medicamentos/**` |
| Serviço no Compose | `farmacia` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

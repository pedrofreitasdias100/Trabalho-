# Auditoria

Registro imutável de eventos, filtros de consulta e paginação.

| Configuração | Valor |
| --- | --- |
| Porta | 8085 |
| Nome no Eureka | auditoria-service |
| Rotas | `/api/auditorias/**` |
| Serviço no Compose | `auditoria` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

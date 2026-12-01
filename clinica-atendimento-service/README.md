# Atendimento

Agendamento, recepção e registro de atendimentos clínicos.

| Configuração | Valor |
| --- | --- |
| Porta | 8083 |
| Nome no Eureka | atendimento-service |
| Rotas | `/api/agendamentos/**`, `/api/atendimentos/**` |
| Serviço no Compose | `atendimento` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

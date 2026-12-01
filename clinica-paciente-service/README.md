# Pacientes

Cadastro de pacientes, prontuários e vínculo com convênios.

| Configuração | Valor |
| --- | --- |
| Porta | 8082 |
| Nome no Eureka | paciente-service |
| Rotas | `/api/pacientes/**`, `/api/prontuarios/**` |
| Serviço no Compose | `paciente` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

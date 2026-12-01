# Colaboradores

Cadastro profissional, especialidade, vínculo com usuário e controle de status.

| Configuração | Valor |
| --- | --- |
| Porta | 8087 |
| Nome no Eureka | colaboradores-service |
| Rotas | `/api/colaboradores/**` |
| Serviço no Compose | `colaboradores` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

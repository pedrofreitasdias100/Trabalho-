# Eureka Server

Registro e descoberta dos serviços da aplicação.

| Configuração | Valor |
| --- | --- |
| Porta | 8761 |
| Nome no Eureka | — |
| Rotas | `/eureka/**` |
| Serviço no Compose | `eureka` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

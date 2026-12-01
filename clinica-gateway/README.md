# API Gateway

Roteamento por descoberta no Eureka e registro automático de auditorias.

| Configuração | Valor |
| --- | --- |
| Porta | 8080 |
| Nome no Eureka | clinica-gateway |
| Rotas | Rotas dos serviços de negócio |
| Serviço no Compose | `gateway` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

# Usuários

Autenticação, emissão de JWT, perfis e administração de usuários.

| Configuração | Valor |
| --- | --- |
| Porta | 8081 |
| Nome no Eureka | usuario-service |
| Rotas | `/api/auth/**`, `/api/usuario/**` |
| Serviço no Compose | `usuario` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

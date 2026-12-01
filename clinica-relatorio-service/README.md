# Relatórios

Consulta aos serviços pelo Eureka e persistência de resumos por tipo e período.

| Configuração | Valor |
| --- | --- |
| Porta | 8086 |
| Nome no Eureka | relatorio-service |
| Rotas | `/api/relatorios/**` |
| Serviço no Compose | `relatorio` |

## Build

```powershell
.\gradlew.bat test bootJar --no-daemon
```

Para executar o conjunto de serviços, utilizar o `compose.yaml` da raiz. Configuração, autenticação e testes de integração estão no [README principal](../README.md).

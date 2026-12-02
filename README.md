# Monitoramento de Máquinas Industriais — CloudTech Solutions

API REST em **Java 17 + Spring Boot 3** para cadastro, consulta, atualização e exclusão de máquinas industriais e de seus dados de produção (consumo em kW, horário de acionamento e peças produzidas).

Projeto da Situação de Aprendizagem *Backend, DevOps e Computação em Nuvem* — SENAI "Roberto Mange".

## Fluxo DevOps

```
Código (Git) → Push/PR no GitHub → GitHub Actions (build + testes MockMvc + JAR) → Deploy automático na Railway
```

- **Versionamento:** branches `main`, `develop` e `feature/*`, com Pull Requests.
- **CI:** `.github/workflows/pipeline.yml` baixa o código, configura o Java 17, instala dependências, compila, roda os testes e gera o JAR.
- **Deploy:** a Railway constrói a imagem pelo `Dockerfile` a cada push na `main`. A porta vem da variável `PORT` (`server.port=${PORT:8080}`).

## Estrutura

```
monitoramento-maquinas/
├── src/main/java/br/senai/cloudtech/maquinas/
│   ├── models/        Maquina.java, Producao.java
│   ├── controller/    MaquinaController.java, ProducaoController.java, HomeController.java
│   └── service/       MonitoramentoService.java
├── src/test/java/...  MaquinaControllerTest.java (JUnit 5 + MockMvc)
├── tests/             Coleção do Thunder Client para testes manuais
├── Dockerfile
├── README.md
├── .gitignore
└── .github/workflows/pipeline.yml
```

## Endpoints

| Método | Endpoint | Descrição | Resposta |
|---|---|---|---|
| GET | `/` | Página inicial com a lista de endpoints | 200 |
| GET | `/status` | Status da aplicação (RF05) | 200 |
| GET | `/versao` | Versão da aplicação | 200 |
| GET | `/maquinas` | Lista as máquinas (RF03) | 200 |
| GET | `/maquinas/{id}` | Consulta uma máquina | 200 / 404 |
| GET | `/maquinas/{id}/historico` | Histórico de produção e consumo da máquina | 200 / 404 |
| POST | `/maquinas/cadastro` | Cadastra uma máquina (RF01) | 201 / 400 |
| PUT | `/maquinas/{id}` | Atualiza uma máquina | 200 / 404 |
| DELETE | `/maquinas/{id}` | Remove uma máquina | 204 / 404 |
| GET | `/producao` | Lista os dados de produção (RF04) | 200 |
| GET | `/producao/{id}` | Consulta um registro de produção | 200 / 404 |
| POST | `/producao` | Registra dados de produção (RF02) | 201 / 404 |
| PUT | `/producao/{id}` | Atualiza um registro de produção | 200 / 404 |
| DELETE | `/producao/{id}` | Remove um registro de produção | 204 / 404 |

### Exemplos

Cadastro de máquina — `POST /maquinas/cadastro`
```json
{ "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" }
```

Registro de produção — `POST /producao`
```json
{ "maquinaId": 1, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150 }
```

Status — `GET /status`
```json
{ "status": "online", "mensagem": "Aplicação de monitoramento em execução" }
```

## Como executar

Requisitos: Java 17 e Maven.

```bash
mvn spring-boot:run        # sobe em http://localhost:8080
mvn test                   # roda os testes automatizados
mvn package                # gera target/monitoramento-maquinas.jar
```

Com Docker:

```bash
docker build -t monitoramento-maquinas .
docker run -p 8080:8080 monitoramento-maquinas
```

## Testes manuais (Thunder Client)

Importe `tests/thunder-collection-maquinas.json` e `tests/thunder-environment-maquinas.json` no Thunder Client (VS Code). Troque a variável `baseUrl` para a URL da Railway para testar em produção.

> Os dados ficam em memória: ao reiniciar a aplicação voltam os dois registros de exemplo.

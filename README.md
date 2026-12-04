# CloudTech: monitoramento industrial e biblioteca

Projeto Spring Boot 3 / Java 17 que reúne os dois cenários presentes no PDF fornecido: monitoramento de máquinas industriais e gerenciamento de livros. A implementação usa armazenamento em memória para manter o exemplo simples; os dados são reiniciados quando a aplicação reinicia.

## Executar localmente

Requisitos: JDK 17+ e Maven 3.9+.

```bash
mvn spring-boot:run
```

A API inicia em `http://localhost:8080`. Para compilar, executar testes e gerar o JAR: `mvn verify`.

## Endpoints

| Método | Rota | Uso |
|---|---|---|
| GET | `/` | Boas-vindas |
| GET | `/status` | Saúde da aplicação (Render health check) |
| GET | `/versao` | Versão publicada |
| GET | `/maquinas` | Lista máquinas |
| GET | `/maquinas/{id}` | Consulta máquina |
| POST | `/maquinas` ou `/maquinas/cadastro` | Cadastra máquina; retorna 201 |
| PUT | `/maquinas/{id}` | Atualiza máquina |
| DELETE | `/maquinas/{id}` | Exclui máquina; retorna 204 |
| GET | `/producao?maquinaId=1` | Consulta registros de produção (filtro opcional) |
| POST | `/producao` | Registra produção; retorna 201 |
| GET | `/livros` | Lista livros |
| GET | `/livros/{id}` | Consulta livro |
| POST | `/livros/cadastrar` | Cadastra livro; retorna 201 |
| PUT | `/livros/alterar/{id}` | Atualiza livro |
| GET | `/documentacao` | Lista rotas disponíveis |

Exemplos JSON:

```json
{"nome":"Máquina CNC 01","tipo":"CNC","setor":"Usinagem","status":"em operação"}
```

```json
{"maquinaId":1,"consumoKw":12.5,"horarioAcionamento":"08:30:00","pecasProduzidas":150}
```

```json
{"titulo":"Introdução à Programação","autor":"João Silva","editora":"Tech Books","ano":2022,"categoria":"Tecnologia","status":"Disponível"}
```

## Testes

`mvn test` executa testes de integração com JUnit 5 e MockMvc para páginas, status, operações CRUD, produção, documentação e códigos HTTP.

## CI e publicação

O workflow `.github/workflows/pipeline.yml` executa `mvn verify` em push para `main`/`develop` e em pull request para `main`; também publica o JAR como artefato da execução. O `Dockerfile` e `render.yaml` permitem criar um serviço Docker no Render a partir do repositório. A aplicação respeita a variável de ambiente `PORT` e usa `/status` como health check.

Para publicar: envie este projeto para um repositório GitHub, crie um Blueprint no Render selecionando esse repositório e aplique a configuração de `render.yaml` (ou crie um Web Service com runtime Docker e Dockerfile na raiz). Após o deploy, use a URL gerada para validar `/status`, `/maquinas`, `/producao`, `/livros` e `/documentacao`. O Render e o GitHub requerem contas e permissões do aluno.

## Roteiro de versionamento sugerido

Crie `main` e `develop`; desenvolva funcionalidades em branches como `feature/maquinas`, `feature/livros` e `feature/ci`, abrindo pull requests para `develop` e depois para `main`. Use commits objetivos, por exemplo `feat: adiciona cadastro de máquinas` e `test: cobre endpoints da biblioteca`.

## Respostas para o relatório

1. **Rastreabilidade:** Git registra quem alterou cada parte, quando e por quê; commits e branches permitem comparar, revisar e reverter mudanças.
2. **Testes no CI/CD:** detectam regressões automaticamente a cada alteração, dando feedback rápido antes da integração/publicação.
3. **Docker:** empacota aplicação e runtime em uma imagem reproduzível, reduzindo diferenças entre desenvolvimento e produção.
4. **Automação do pipeline:** checkout, configuração do Java 17, cache/resolução Maven, compilação, testes e armazenamento do JAR.
5. **Monitoramento:** health checks e métricas ajudam a detectar indisponibilidade e degradação para orientar recuperação.
6. **Riscos do deploy manual:** erro humano, versões divergentes, falhas difíceis de reproduzir, demora e pouca rastreabilidade.
7. **Próxima versão DevOps:** persistência PostgreSQL, deploy automatizado com aprovação, métricas/logs/alertas, análise de segurança e testes de carga.

## Relatório de evidências a completar

Inclua o link do repositório e da aplicação Render; prints reais do histórico de commits, branches/PRs, testes, execução verde do GitHub Actions, chamadas GET/POST/PUT/DELETE no Thunder Client e `/status` na URL publicada. Para a apresentação oral, explique o fluxo: commit/push → CI compila e testa → revisão/merge → Render constrói a imagem e publica → health check valida `/status`. Não insira capturas simuladas: elas devem ser obtidas após publicar usando suas contas.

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
| GET | `/status` | Status da aplicação (health check do Render) |
| GET | `/versao` | Versão publicada |
| GET | `/maquinas` | Lista máquinas |
| GET | `/maquinas/{id}` | Consulta máquina |
| POST | `/maquinas` ou `/maquinas/cadastro` | Cadastra máquina; retorna 201 |
| PUT | `/maquinas/{id}` | Atualiza máquina |
| DELETE | `/maquinas/{id}` | Exclui máquina; retorna 204 |
| GET | `/producao?maquinaId=1` | Consulta registros de produção (filtro opcional) |
| GET | `/maquinas/{id}/historico` | Histórico de produção e consumo da máquina (totais + registros) |
| POST | `/producao` | Registra produção; retorna 201 |
| GET | `/livros` | Lista livros |
| GET | `/livros/{id}` | Consulta livro |
| POST | `/livros/cadastrar` | Cadastra livro; retorna 201 |
| PUT | `/livros/alterar/{id}` | Atualiza livro |
| DELETE | `/livros/{id}` | Exclui livro; retorna 204 |
| GET | `/documentacao` | Lista rotas disponíveis |

Exemplos JSON:

```json
{"nome":"Máquina CNC 01","tipo":"CNC","setor":"Usinagem","status":"em operação"}
```

```json
{"maquinaId":1,"consumoKw":12.5,"horarioAcionamento":"08:30","pecasProduzidas":150}
```

```json
{"titulo":"Introdução à Programação","autor":"João Silva","editora":"Tech Books","ano":2022,"categoria":"Tecnologia","status":"Disponível"}
```

## Testes automatizados

`mvn test` executa 18 testes com JUnit 5 e MockMvc, separados em três classes:

- `AplicacaoControllerTest`: `/`, `/status`, `/versao` e `/documentacao`;
- `MaquinaControllerTest`: cadastro, listagem, alteração e exclusão de máquinas, registro de produção e histórico;
- `LivroControllerTest`: cadastro, listagem, consulta por ID, alteração, exclusão e 404 para ID inexistente.

## Testes manuais (Thunder Client)

A pasta `thunder-client/` tem duas coleções prontas (formato Postman, que o Thunder Client importa):

- `CloudTech-Local.postman_collection.json`: `http://localhost:8080`;
- `CloudTech-Render.postman_collection.json`: URL publicada no Render.

No VS Code: Thunder Client → Collections → menu (☰) → **Import** → escolha o arquivo. Execute as requisições na ordem (01 a 18).

## CI/CD (GitHub Actions)

O workflow `.github/workflows/pipeline.yml` roda em todo push e pull request para `main` e `develop`:

1. baixa o código-fonte;
2. configura o Java 17;
3. instala as dependências com Maven;
4. compila a aplicação;
5. executa os testes JUnit 5 + MockMvc;
6. gera o arquivo JAR;
7. mostra um resumo dos testes na página da execução;
8. salva o JAR como artefato.

Em push na `main`, o job **Deploy no Render** só roda se o build e os testes passarem. Ele dispara o deploy (secret opcional `RENDER_DEPLOY_HOOK`) e confere se `/status` responde `online` em produção.

## Deploy (Render)

URL pública: https://monitoramento-cloudtech.onrender.com

O enunciado pede a Railway, mas os créditos gratuitos da conta acabaram. Por isso a publicação foi feita no Render, que oferece o mesmo fluxo: conecta o repositório do GitHub, constrói a imagem pelo `Dockerfile` e publica automaticamente a cada push na `main`. O `render.yaml` define o serviço Docker e usa `/status` como health check. A porta vem da variável de ambiente `PORT` (`server.port=${PORT:8080}` no `application.properties`).

Observação: o plano gratuito "dorme" após um tempo sem acesso, e a primeira requisição pode levar cerca de 1 minuto. Os dados ficam em memória e são apagados a cada reinício ou deploy.

## Estrutura de branches

- `main`: versão publicada;
- `develop`: integração;
- `feature/*`: uma branch por funcionalidade (`feature/melhorias-api`, `feature/testes`, `feature/pipeline-cicd`, `feature/documentacao`, `feature/relatorio-evidencias`), integradas em `develop` por merge/pull request e depois em `main`.

## Respostas para o relatório

1. **Rastreabilidade:** Git registra quem alterou cada parte, quando e por quê; commits e branches permitem comparar, revisar e reverter mudanças.
2. **Testes no CI/CD:** detectam regressões automaticamente a cada alteração, dando feedback rápido antes da integração/publicação.
3. **Docker:** empacota aplicação e runtime em uma imagem reproduzível, reduzindo diferenças entre desenvolvimento e produção.
4. **Automação do pipeline:** checkout, configuração do Java 17, cache/resolução Maven, compilação, testes e armazenamento do JAR.
5. **Monitoramento:** health checks e métricas ajudam a detectar indisponibilidade e degradação para orientar recuperação.
6. **Riscos do deploy manual:** erro humano, versões divergentes, falhas difíceis de reproduzir, demora e pouca rastreabilidade.
7. **Próxima versão DevOps:** persistência PostgreSQL, deploy automatizado com aprovação, métricas/logs/alertas, análise de segurança e testes de carga.

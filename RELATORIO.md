# Relatório da atividade — CloudTech

## Identificação

- Aluno(a): ______________________________________________
- Turma: ____________________  Data: ____/____/________
- Repositório GitHub: https://github.com/eduleoncio/monitoramento-cloudtech
- Aplicação publicada: ____________________________________

## Objetivo

Desenvolver e publicar uma API REST com Java e Spring Boot para monitoramento de máquinas industriais e gerenciamento de livros, aplicando versionamento, testes automatizados e integração contínua.

## Funcionalidades e endpoints

- `GET /`: mensagem de boas-vindas.
- `GET /status`: status da aplicação.
- `GET /versao`: versão da API.
- `GET /maquinas`, `GET /maquinas/{id}`, `POST /maquinas`, `PUT /maquinas/{id}`, `DELETE /maquinas/{id}`: operações de máquinas.
- `GET /producao`, `POST /producao`: consulta e registro de produção e consumo.
- `GET /livros`, `GET /livros/{id}`, `POST /livros/cadastrar`, `PUT /livros/alterar/{id}`: operações da biblioteca.
- `GET /documentacao`: documentação resumida das rotas.

## Evidências

Anexar capturas reais, com método, URL, status e resposta visíveis.

1. Repositório e histórico de commits: [inserir captura]
2. Branches `main`, `develop` e funcionalidade: [inserir captura]
3. Pull request e revisão: [inserir captura]
4. Testes JUnit/MockMvc executados localmente: [inserir captura]
5. GitHub Actions concluído com sucesso: [inserir captura]
6. Thunder Client local: GET, POST, PUT e DELETE: [inserir capturas]
7. URL Render e resposta de `/status`: [inserir captura]
8. Endpoints publicados de máquinas e livros: [inserir capturas]

> Substitua os marcadores pelas capturas obtidas no seu ambiente. Não apresente estes marcadores como evidências concluídas.

## Respostas

**Como o controle de versão contribui para a rastreabilidade?**  
Cada commit registra uma alteração e sua autoria, permitindo revisar diferenças, localizar regressões e recuperar versões anteriores.

**Qual a importância dos testes automatizados no CI/CD?**  
Eles verificam o comportamento da aplicação de modo repetível e sinalizam problemas antes de integrar ou publicar uma alteração.

**Como o Docker padroniza o ambiente?**  
A imagem reúne o runtime e a aplicação, tornando o processo de execução mais consistente entre ambientes.

**Quais etapas o pipeline automatiza?**  
Checkout do código, configuração do Java 17, resolução das dependências Maven, compilação, execução dos testes e armazenamento do JAR como artefato.

**Como o monitoramento contribui para a disponibilidade?**  
O health check em `/status` permite ao provedor verificar se a aplicação responde; logs ajudam a investigar falhas.

**Quais problemas podem ocorrer com deploy manual?**  
Erros humanos, versões inconsistentes, demora, dificuldade para reproduzir falhas e pouca rastreabilidade.

**Como melhorar o processo DevOps em uma próxima versão?**  
Adicionar banco persistente, métricas e alertas, análise de segurança e um fluxo de deploy com revisão e aprovação.

## Fluxo DevOps apresentado

Alteração em branch de funcionalidade → commit e push → pull request para `develop` → GitHub Actions compila e executa testes → revisão e merge → Render constrói e publica a aplicação → health check verifica `/status`.

## Limitação conhecida

Os dados de máquinas, produção e livros são mantidos em memória. Eles são reiniciados quando a aplicação reinicia ou é publicada novamente.

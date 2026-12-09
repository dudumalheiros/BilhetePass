# BilhetePass

Plataforma de venda de ingressos para eventos: o organizador publica o evento e configura
tipos de ingresso, lotes, cupons e cortesias; o comprador reserva, identifica os titulares,
paga e recebe os ingressos; a equipe de entrada valida os ingressos na portaria; e o
atendimento analisa categorias especiais, chamados e reembolsos. Na comunidade, os participantes
publicam perguntas e avaliações, e a equipe analisa denúncias por evento.

Projeto da disciplina **Requisitos, Projeto de Software e Validação** — CESAR School, 2026.2

## Artefatos

| Artefato | Onde |
|---|---|
| Divisão das funcionalidades e responsáveis | [`docs/funcionalidades.md`](docs/funcionalidades.md) |
| Especificação das funcionalidades | `docs/<subdomínio>/funcionalidades/` |
| Modelos de projeto (Context Mapper e DBML) | `docs/<subdomínio>/projeto.cml` · [`docs/projeto.dbml`](docs/projeto.dbml) |
| Cenários de teste (Gherkin) | `dominio-<subdomínio>/src/test/resources/features/` |
| Protótipos de alta fidelidade | [arquivo no Figma](https://www.figma.com/design/h9u9rf0fy4P0P2jeQlfWvl/Projeto-Requisitos) · exports em `docs/prototipos/` |
| Protótipo navegável | `docs/demo/index.html` |
| Mapa da história do usuário | `docs/mapa/` |
| Histórias de usuário (escopo anterior, desatualizado) | [`docs/historias.md`](docs/historias.md) |
| Declaração de uso de IA | [`docs/ia/`](docs/ia/) |

O escopo de referência é o do PDF "Fluxos e funcionalidades". O `docs/historias.md` segue
uma decomposição anterior, com locação de espaços e repasse financeiro, e não vale mais.

## Funcionalidades

Cada integrante entrega **2 funcionalidades difíceis**, juntando as pequenas em funcionalidades
completas. A dificuldade é uma estimativa a confirmar com o professor.

| # | Funcionalidade | Subdomínio | Responsável | Status |
|---|---|---|---|---|
| 1 | Gestão de eventos | eventos (F001) | Eduardo Malheiros | Concluída |
| 2 | Central de atendimento | atendimento (F001) | Eduardo Malheiros | Concluída |
| 3 | Compra de ingressos | vendas (F001) | Caio Fonseca | Concluída |
| 4 | Gestão do ingresso emitido | vendas (F002) | Caio Fonseca | Concluída |
| 5 | Oferta de ingressos | eventos (F002) | A definir | Concluída |
| 6 | Categoria especial | atendimento (F002) | A definir | Concluída |
| 7 | Comunidade e moderação | comunidade (F001) | A definir | Concluída |
| 8 | Comunicação | comunicacao (F001) | A definir | Implementada, aguardando validação |
| 9 | Repasse financeiro | financeiro (F001) | A definir | Implementada, aguardando validação |
| 10 | Locação de espaços | espacos (F001) | A definir | Implementada, aguardando validação |
| 11 | Gestão da programação do evento | eventos (F003) | A definir | Implementada, aguardando validação |
| 12 | Modelos de resposta (complementar, sem vídeo) | atendimento (F003) | Eduardo Malheiros | Concluída |
| 13 | Patrocinadores (complementar, sem vídeo) | eventos (F004) | Eduardo Malheiros | Concluída |

O escopo de cada funcionalidade e as pendências estão em [`docs/funcionalidades.md`](docs/funcionalidades.md).

### Acesso pelo painel inicial

- **Organizador** — abra **Gerenciar eventos e oferta de ingressos**, escolha o evento e clique em **Gerenciar oferta**.
- **Comprador** — use **Solicitar categoria especial** para enviar o comprovante e acompanhar a decisão. Em **Comunidade e avaliações**, escolha o evento para participar. A avaliação exige check-in do titular.
- **Equipe autorizada** — abra **Analisar categoria especial** ou **Moderar publicações** para consultar as solicitações ou denúncias dos seus eventos.

Os exemplos das operações estão em [Oferta, categoria especial e comunidade](docs/operacoes-funcionalidades-5-6-7.md).

## Equipe

| Integrante | E-mail | Funcionalidades |
|---|---|---|
| Eduardo Malheiros | emlj@cesar.school | 1 e 2 (eventos e atendimento); 12 e 13 complementares, fora da avaliação |
| Caio Fonseca | cmaf@cesar.school | 3 e 4 (vendas) |
| Lucas Souto | *(falta)* | *a definir (5 a 8)* |
| George Filho | gdpf@cesar.school | *a definir (5 a 8)* |

## Como trabalhamos

O projeto usa o método D5 e segue o processo descrito em [`AGENTS.md`](AGENTS.md), com um
passo por habilidade em `.agents/skills`: especificar funcionalidade, especificar testes,
projetar software, desenvolver domínio e testes, projetar banco, infraestrutura, backend e
frontend. Há um exemplo completo em `.agents/d5/exemplo/`.

Cada integrante trabalha só no módulo do seu subdomínio (`dominio-eventos`, `dominio-vendas`,
`dominio-atendimento`, `dominio-comunidade`, `dominio-comunicacao`, `dominio-financeiro`, `dominio-espacos`). Criar um subdomínio novo altera o `pom.xml` da raiz e afeta todos,
então deve ser combinado antes.

## Tecnologias

Java 25 · Spring Boot 4.1.1 · Maven · Cucumber · Mockito · Context Mapper · DBML · Angular ·
Bootstrap · D5

## Como executar

Requer Java 25 e Maven.

```
mvn -pl ui-backend -am test                 # compila e roda os testes
mvn spring-boot:test-run -pl ui-backend     # executa o backend
```


Para iniciar o frontend, abra outro terminal na pasta `ui-frontend/src/main/angular`, instale as dependências com `npm ci` e execute `npm start`. A página inicial fica em `http://localhost:4200/inicio`. No ambiente de demonstração, o comprador usa `u` / `u` e o administrador usa `a` / `a`.

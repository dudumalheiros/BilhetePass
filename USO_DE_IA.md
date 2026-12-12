# Declaração de uso de IA

Este documento declara como cada integrante do grupo usou ferramentas de
inteligência artificial no desenvolvimento do BilhetePass. A ferramenta principal
foi o **Claude Code** (Anthropic), usado como assistente de programação a partir
das skills e do `AGENTS.md` do repositório (MDE, DDD, CQRS, BDD, arquitetura limpa).
Todo o código gerado foi revisado, testado e integrado pelo integrante responsável.

---

## Caio Fonseca

**Ferramenta:** Claude Code (sessões no VS Code).

**Funcionalidades:** 3 (Compra de ingressos) e 4 (Gestão do ingresso emitido), no
subdomínio `vendas`.

**O que foi feito com o apoio do Claude:**

- **Especificação e modelagem:** documentos das funcionalidades (`docs/vendas/funcionalidades/F001.md`
  e `F002.md`), operações, modelo CML e DBML do subdomínio `vendas`.
- **Domínio e testes (BDD):** agregados de compra, pedido, reserva, cupom, pagamento (cartão e PIX),
  emissão de ingressos e fila de espera, além da gestão do ingresso emitido (consultar QR code,
  editar titular, transferir, cancelar e check-in na portaria). Features Cucumber e step definitions.
- **Camadas de aplicação, infraestrutura e backend:** serviços, repositórios JPA, controladores REST
  e testes de repositório e de controlador.
- **Frontend Angular:** telas de compra com contador de reserva, ingressos em cartões com QR code,
  detalhe do ingresso, fila de espera (incluindo sair da fila) e catálogo de eventos em cartões.
  Também a tela de entrada, o locale pt-BR e o ajuste de visibilidade por perfil (comprador).
- **Apoio às demonstrações:** relógio simulado, usuário comprador, lote esgotado, dados de exemplo
  e proxy do frontend.
- **Correções e refinamentos:** restrição da correção do titular ao nome, correção de teste REST
  com CSRF e atualização do status no README.

**Como usei:** descrevi a funcionalidade, o Claude propôs a especificação e o código seguindo as
skills do projeto, e eu revisei, executei os testes e pedi ajustes. As decisões de regra de negócio
foram minhas. O histórico está nos commits de `caiopaguebembrasil`.

---

## Eduardo Malheiros

**Ferramenta:** Claude Code (sessões no terminal).

**Funcionalidades:** 1 (Gestão de eventos) e 2 (Central de atendimento), nos subdomínios `eventos`
e `atendimento`; 12 (Modelos de resposta) e 13 (Patrocinadores) como complementares, fora da
avaliação.

**O que foi feito com o apoio do Claude:**

- **Concepção do projeto:** apoio na organização da documentação inicial, do backlog do organizador,
  do mapa da história do usuário, do deck da apresentação, do site e dos protótipos HTML navegáveis
  a partir das telas do Figma, e no redesenho do domínio (locação de espaços, avaliações e repasse).
- **Especificação e modelagem:** adoção do método D5, documentos das funcionalidades
  (`docs/eventos/funcionalidades/F001.md`, `docs/atendimento/funcionalidades/F001.md`), operações,
  modelos CML e DBML dos subdomínios `eventos` e `atendimento`.
- **Domínio e testes (BDD):** agregados de evento (lotes, publicação, reagendamento, cancelamento
  com estorno) e de chamado (dúvidas, reembolso proporcional à antecedência, decisão da equipe),
  features Cucumber e step definitions com Mockito.
- **Camadas de aplicação, infraestrutura e backend:** serviços, repositórios JPA, testes de
  repositório e controladores REST, incluindo as autorizações por papel.
- **Frontend Angular:** telas de pesquisa, edição, publicação, reagendamento e cancelamento de
  eventos; abertura, conversa, encerramento e decisão de reembolso nos chamados; alinhamento ao
  design system dos protótipos e painéis separados por papel.
- **Funcionalidades complementares:** modelos de resposta da equipe de atendimento e cadastro de
  patrocinadores com validação de CNPJ, nas mesmas camadas.
- **Integração e correções:** revisão dos commits do grupo, correção do build da comunicação e da
  sintaxe dos modelos CML, correção do erro 500 ao salvar eventos e da edição de lotes em rascunho.

**Como usei:** descrevi cada funcionalidade e suas regras, o Claude propôs a especificação e o código
seguindo as skills do projeto, e eu revisei, executei os testes, conferi as telas no navegador e
pedi ajustes. As decisões de regra de negócio foram minhas. O histórico está nos commits de
`dudumalheiros`.

---

## George Filho

**Ferramenta:** Claude (Anthropic).

**Funcionalidades:** 5 (Oferta de ingressos), 6 (Categoria especial), 7 (Comunidade e moderação) e
11 (Gestão da programação do evento).

**Como usei:** como assistente de programação. A partir das regras que defini, o Claude propôs
código, testes e documentação; eu revisei, executei os testes, conferi as telas e decidi as regras
de negócio.

---

## Lucas Souto

**Ferramenta:** Claude (Anthropic), em conversa no Claude.ai, com geração e edição de arquivos do projeto.

**Funcionalidades:** 8 (Comunicação), no subdomínio `comunicacao`; 9 (Repasse financeiro) e 10 (Locação de espaços), nos subdomínios `financeiro` e `espacos`.

**O que foi feito com o apoio da IA:**

- **Especificação e modelagem:** documentos das funcionalidades (`docs/comunicacao/funcionalidades/F001.md`,
  `docs/financeiro/funcionalidades/F001.md` e `docs/espacos/funcionalidades/F001.md`), operações, modelos CML e
  DBML de cada subdomínio e atualização do mapa de telas e da lista de funcionalidades.
- **Domínio e testes (BDD):** comunicados por lote e aos seguidores, com enquete e votação única por pessoa;
  repasse financeiro com carência de 3 dias, taxa de serviço de 10%, um repasse ativo por evento e análise
  (pagar ou recusar) por administrador; locação de espaços com antecedência mínima, duração, capacidade,
  conflito de horário, prazo de pagamento e reembolso proporcional ao cancelamento. Features Cucumber e step
  definitions com Mockito para os três subdomínios.
- **Camadas de aplicação, infraestrutura e backend:** projeções e consultas, repositórios JPA, consultas somente
  leitura entre subdomínios, gateways simulados de repasse e de pagamento, controladores REST e as autorizações
  por papel exibidas no frontend.
- **Frontend Angular:** telas de comunicados e enquetes, repasse financeiro (solicitação pelo organizador e análise
  pelo financeiro) e locação de espaços, com as rotas e os botões na tela inicial.
- **Dados de demonstração e correções:** evento encerrado e espaços de exemplo, conta de usuário do financeiro e
  a regra de separação de funções do repasse (quem integra a equipe do evento não analisa repasses), além de
  correções de compilação e de carregamento das listas da enquete encontradas ao executar o sistema.

**Como usei:** descrevi as funcionalidades, o Claude propôs a especificação e o código seguindo as skills e o
`AGENTS.md` do projeto, e eu revisei, executei o build, rodei os testes do repasse e conferi as telas no navegador,
apontando problemas e pedindo ajustes. A decisão de impedir que o organizador analise o próprio repasse foi minha.

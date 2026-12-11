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

**Ferramenta:** *(preencher)*

**Funcionalidades:** *(preencher)*

**O que foi feito com o apoio da IA:** *(preencher)*


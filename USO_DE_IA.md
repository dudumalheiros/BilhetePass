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

**Ferramenta:** *(preencher)*

**Funcionalidades:** 1 (Gestão de eventos), 2 (Central de atendimento), 12 (Modelos de resposta)
e 13 (Patrocinadores).

**O que foi feito com o apoio da IA:** *(preencher)*

---

## George Filho

**Ferramenta:** *(preencher)*

**Funcionalidades:** *(preencher)*

**O que foi feito com o apoio da IA:** *(preencher)*

---

## Lucas Souto

**Ferramenta:** *(preencher)*

**Funcionalidades:** *(preencher)*

**O que foi feito com o apoio da IA:** *(preencher)*


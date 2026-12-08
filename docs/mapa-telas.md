# Mapa das telas do Figma para as funcionalidades

O arquivo do Figma foi desenhado para os 19 fluxos originais. A divisão de
trabalho em `funcionalidades.md` juntou esses fluxos em 8 funcionalidades. Esta
tabela diz, para cada fluxo do Figma, em qual funcionalidade ele caiu e de quem
é a responsabilidade, para ninguém implementar tela de fluxo que não é seu.

Os códigos entre colchetes são os nomes dos frames no Figma, como aparecem em
`fluxos.html` e nos nomes dos arquivos exportados.

| Fluxo no Figma | Funcionalidade | Subdomínio | Responsável |
|---|---|---|---|
| F01 Preparar e publicar evento | 1 Gestão de eventos | eventos F001 | Eduardo |
| F03 Reagendar evento publicado | 1 Gestão de eventos | eventos F001 | Eduardo |
| F04 Cancelar evento publicado | 1 Gestão de eventos | eventos F001 | Eduardo |
| F10 Processar reembolso individual | 2 Central de atendimento | atendimento F001 | Eduardo |
| F18 Abrir atendimento sobre um pedido | 2 Central de atendimento | atendimento F001 | Eduardo |
| F06 Reservar ingressos | 3 Compra de ingressos | vendas F001 | Caio |
| F07 Concluir compra e emitir ingressos | 3 Compra de ingressos | vendas F001 | Caio |
| F09 Gerenciar lista de espera | 3 Compra de ingressos | vendas F001 | Caio |
| F11 Transferir titularidade de ingresso | 4 Gestão do ingresso emitido | vendas F002 | Caio |
| F02 Gerenciar lotes de ingressos | 5 Oferta de ingressos | eventos F002 | a definir |
| F05 Emitir cortesias | 5 Oferta de ingressos | eventos F002 | a definir |
| F08 Gerenciar descontos por cupom | 5 Oferta de ingressos | eventos F002 | a definir |
| F12 Conceder acesso a categoria especial | 6 Categoria especial | atendimento F002 | a definir |
| F13 Perguntas e comentários públicos | 7 Comunidade e moderação | comunidade F001 | a definir |
| F14 Avaliar o evento | 7 Comunidade e moderação | comunidade F001 | a definir |
| F15 Moderar comentários e avaliações | 7 Comunidade e moderação | comunidade F001 | a definir |
| F16 Publicar comunicados aos titulares | 8 Comunicação | comunicacao F001 | a definir |
| F17 Seguir organizadores | 8 Comunicação | comunicacao F001 | a definir |
| Repasse financeiro (sem fluxo no Figma) | 9 Repasse financeiro | financeiro F001 | a definir |
| Locação de espaços (sem fluxo no Figma) | 10 Locação de espaços | espacos F001 | a definir |
| F19 Realizar enquetes com titulares | 8 Comunicação | a definir | a definir |

As telas de check-in (`checkin-participantes`, `checkin-estados-erro`) e as de
ingresso emitido (`meus-ingressos`, `PROTO · Ingresso QR`) pertencem à
funcionalidade 4. As telas de compra (`selecao-de-ingressos`,
`checkout-pagamento`, `identificacao-de-participantes`, `confirmacao-compra` e a
série `PROTO · Comprador`) pertencem à funcionalidade 3.

## Telas das funcionalidades 1 e 2

Inventário do que existe no Figma para as duas funcionalidades do Eduardo.

### 1 Gestão de eventos

F01 não tem pasta própria no export: seu fluxo está nos arquivos soltos da série
`PROTO · Organizador`.

- `criacao-de-evento` e `PROTO · Organizador · 01 Cadastro inicial`: etapa 1 do
  passo a passo, com os dados do evento e o local.
- `PROTO · Organizador · 04 Revisão`: etapa de revisão, com o painel Resumo.
- `PROTO · Organizador · Publicação bloqueada`: publicação indisponível, com a
  checklist apontando capacidade excedida e ausência de lote vigente.
- `PROTO · Organizador · Rascunho salvo` e `05 Publicado simulado`: desfechos.
- `PROTO · Organizador · 02 Configuração sem vendas` e `03 Lotes corrigidos`:
  etapa 2 do passo a passo. **O conteúdo dessa etapa é da funcionalidade 5**, que
  gerencia tipos de ingresso e lotes. A funcionalidade 1 só depende do resultado
  dela para publicar.
- F03 `[date]`, `[dated]`, `[dateBad]`: reagendamento.
- F04 `[cancel]`, `[cancelled]`, `[cancelLog]`: cancelamento.
- `Painel do organizador [org]`: menu de ações do organizador.

### 2 Central de atendimento

- F18 `[help]`, `[helpOpen]`, `[helpReview]`, `[helpDone]`, `[helpDenied]`:
  abertura, resposta, encerramento e acesso negado.
- F10 `[refund]`, `[refundSent]`, `[refundReview]`, `[refundOk]`, `[refundNo]`,
  `[refundLog]`: solicitação, análise, aprovação, recusa e estorno repetido.
- `Central de solicitações [staff]`: menu de ações da equipe autorizada.

## Divergências entre o Figma e o modelo atual

Levantadas ao comparar as telas acima com o código já desenvolvido.

### Campos que o Figma tem e o domínio não

Resolvidos:

- Evento: categoria, classificação etária e o par de instantes de início e de
  término no lugar de uma data só.
- Chamado: assunto, separado da primeira mensagem.
- Reembolso: motivo escolhido de uma lista, no lugar de texto livre.

Em aberto:

- Local: endereço. O `LocalJpa` tem apenas nome e capacidade.
- Pedido: o valor pago aparece nas telas de reembolso do Figma. O domínio já o
  obtém por `IPedidoConsulta.buscarValor`, mas ele não sobe até a tela.

### Decisões a confirmar com o grupo

- No Figma, reembolso e chamado são fluxos distintos, com identificadores
  próprios (`RE-243` e `AT-018`) e papéis diferentes: F10 é do organizador e F18
  é da equipe autorizada. O modelo atual os unifica no agregado `Chamado`, com um
  atributo de tipo.
- A funcionalidade 6 possui uma solicitação própria de categoria especial. A reserva consulta a autorização do comprador para o evento e a categoria informados.
- A criação do evento aceita lotes iniciais. Depois de salvar, a gestão de tipos, lotes, campanhas e cortesias fica em **Eventos → Gerenciar oferta**.

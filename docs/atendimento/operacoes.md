# Operações da API — atendimento

Além das operações padrão que o framework D5 fornece para todo agregado, a funcionalidade F001
utiliza as operações a seguir. A inclusão padrão não é usada: um chamado é aberto pela operação
`abrir`, que o monta a partir do pedido.

## GET /backend/atendimento/chamado/{identificador}/visualizacao

Responde o chamado e as autorizações do usuário sobre ele. Utilizada pelo resolvedor da rota
`/atendimento/chamado/{identificador}/visualizacao`.

Exemplo:

```
GET /backend/atendimento/chamado/C10/visualizacao

200
{
  "agregado": {
    "identificador": "C10",
    "pedido": "1",
    "evento": "E1",
    "comprador": "u",
    "tipo": "REEMBOLSO",
    "situacao": "ABERTO",
    "abertoEm": "2026-12-04T00:56:49.382018Z",
    "mensagens": [
      {
        "autor": "COMPRADOR",
        "texto": "Tive um imprevisto e não poderei comparecer ao evento.",
        "enviadaEm": "2026-12-04T00:56:49.371811Z"
      }
    ]
  },
  "autorizacoes": {
    "incluir": false, "buscar": true, "alterar": false, "excluir": false,
    "responder": true, "encerrar": true, "decidir": true
  }
}
```

## POST /backend/atendimento/chamado/abrir

Abre um chamado sobre um pedido do próprio comprador (RN001). Utilizada pela rota
`/atendimento/chamado/inclusao`.

Corpo:

```json
{
  "identificador": "C10",
  "pedido": "1",
  "assunto": "Não poderei comparecer ao evento",
  "tipo": "REEMBOLSO",
  "motivo": "IMPOSSIBILIDADE_DE_COMPARECIMENTO",
  "texto": "Tive um imprevisto e não poderei comparecer ao evento."
}
```

`tipo` é `DUVIDA` ou `REEMBOLSO`. `motivo` é obrigatório quando o tipo é `REEMBOLSO` e precisa ser
ausente nos demais casos; os valores são `IMPOSSIBILIDADE_DE_COMPARECIMENTO`, `COMPRA_EM_DUPLICIDADE`,
`DESISTENCIA` e `OUTRO`. Responde 200 sem conteúdo.

Recusa com 403 quando o pedido não é do usuário autenticado (RN001) e com 409, para um chamado de
reembolso, quando o pedido não está pago, está cancelado ou já possui outro reembolso em análise
(RN004).

Exemplos de recusa:

```
POST /backend/atendimento/chamado/abrir
{ "identificador": "C9", "pedido": "2", "assunto": "Reembolso", "tipo": "REEMBOLSO",
  "motivo": "DESISTENCIA", "texto": "Quero reembolso" }

409 {"mensagem": "O pedido 2 não está pago"}
```

```
POST /backend/atendimento/chamado/abrir
{ "identificador": "C3", "pedido": "1", "tipo": "REEMBOLSO", "texto": "Reforçando" }

409 {"mensagem": "Já existe um chamado de reembolso em análise sobre o pedido 1"}
```

## POST /backend/atendimento/chamado/{identificador}/responder

Acrescenta ao chamado uma mensagem da equipe do evento (RN002). Utilizada pela rota
`/atendimento/chamado/{identificador}/visualizacao`.

Corpo:

```json
{ "texto": "Pode transferir até 24h antes." }
```

Responde 200 sem conteúdo. Recusa com 403 quando o usuário não pertence à equipe do evento.

Exemplo de recusa, com o próprio comprador tentando responder:

```
POST /backend/atendimento/chamado/C1/responder
{ "texto": "alguém aí?" }

403 {"mensagem": "Ação não autorizada"}
```

## POST /backend/atendimento/chamado/{identificador}/encerrar

Encerra o chamado sem alterar o pedido (RN003). Utilizada pela rota
`/atendimento/chamado/{identificador}/visualizacao`.

Corpo:

```json
{ "texto": "Dúvida esclarecida." }
```

Responde 200 sem conteúdo.

## POST /backend/atendimento/chamado/{identificador}/aprovar-reembolso

Aprova o reembolso, estorna o pedido pelo valor proporcional à antecedência e encerra o chamado
(RN005, RN006 e RN008). Utilizada pela rota `/atendimento/chamado/{identificador}/visualizacao`.

Não possui corpo. Responde 200 sem conteúdo.

O valor estornado é integral a mais de 7 dias do evento, metade entre 7 e 2 dias e nenhum a menos de
2 dias; um evento cancelado é sempre estornado integralmente (RN008).

Recusa com 409 quando o chamado já foi decidido (RN006):

```
POST /backend/atendimento/chamado/C2/aprovar-reembolso

409 {"mensagem": "O chamado C2 já foi decidido"}
```

## POST /backend/atendimento/chamado/{identificador}/recusar-reembolso

Recusa o reembolso, preservando o estado do pedido, e encerra o chamado (RN007). Utilizada pela rota
`/atendimento/chamado/{identificador}/visualizacao`.

Corpo:

```json
{ "texto": "Solicitação fora do prazo previsto em contrato." }
```

Responde 200 sem conteúdo. Recusa com 409 quando o chamado já foi decidido.

## F003 - Modelos de resposta

A funcionalidade usa apenas as operações padrão que o framework D5 fornece para todo agregado,
sob o caminho `/backend/atendimento/modelo-de-resposta`: `pesquisa`, `{identificador}/alteracao`, `incluir`,
`{identificador}/alterar` e `{identificador}/excluir`. A desativação e a reativação são
alterações do indicador `ativo`. As regras de negócio recusam a operação com a mensagem
correspondente: 422 para dados inválidos e 409 para conflitos, como duplicidade ou alteração de
um registro inativo.

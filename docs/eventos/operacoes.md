# Operações da API — eventos

Além das operações padrão que o framework D5 fornece para todo agregado
(`GET /backend/eventos/evento/inclusao`, `POST /backend/eventos/evento/incluir`,
`GET /backend/eventos/evento/{identificador}/alteracao`,
`POST /backend/eventos/evento/{identificador}/alterar`,
`GET /backend/eventos/evento/{identificador}/exclusao`,
`POST /backend/eventos/evento/{identificador}/excluir` e
`GET /backend/eventos/evento/pesquisa`), a funcionalidade F001 utiliza as operações a seguir.

O corpo de inclusão e de alteração de um evento tem `identificador`, `nome`, `descricao`,
`categoria` (`FESTIVAL`, `SHOW`, `TEATRO`, `ESPORTE` ou `CONGRESSO`), `classificacaoEtaria`
(`LIVRE`, `DEZ_ANOS`, `DOZE_ANOS`, `QUATORZE_ANOS`, `DEZESSEIS_ANOS` ou `DEZOITO_ANOS`), `local`,
`inicio`, `termino`, `lotes` e `cupons`. A alteração não modifica `inicio` nem `termino` (RN007):
para isso existe a operação de reagendamento.

## GET /backend/eventos/evento/locais

Lista os locais disponíveis, com identificador, nome e capacidade, para que o formulário ofereça a
escolha do local e confira a capacidade antes da publicação.

## POST /backend/eventos/evento/{identificador}/publicar

Publica um evento em rascunho. Utilizada pela rota `/eventos/evento/pesquisa`.

Não possui corpo. Responde 200 sem conteúdo.

Recusa com 409 e `{"mensagem": "..."}` quando o evento já foi publicado (RN003), quando não possui
nenhum lote válido (RN001) ou quando a soma das quantidades dos lotes excede a capacidade do local
(RN002).

Exemplo de recusa:

```
POST /backend/eventos/evento/E3/publicar

409 {"mensagem": "O evento E3 não possui nenhum lote válido"}
```

## POST /backend/eventos/evento/{identificador}/reagendar

Reagenda um evento publicado, preservando os ingressos já vendidos. Utilizada pela rota
`/eventos/evento/pesquisa`.

Corpo:

```json
{ "novoInicio": "2027-03-20T20:00:00", "novoTermino": "2027-03-21T02:00:00" }
```

Responde 200 sem conteúdo. Recusa com 409 quando o evento não está publicado, quando o novo término
antecede o novo início (RN008) ou quando o novo início é anterior ao fim da vigência de algum lote
(RN004).

Exemplo de recusa:

```
POST /backend/eventos/evento/E1/reagendar
{ "novoInicio": "2027-02-01T20:00:00", "novoTermino": "2027-02-02T02:00:00" }

409 {"mensagem": "A nova data é incompatível com a vigência do lote L1A"}
```

## POST /backend/eventos/evento/{identificador}/cancelar

Cancela um evento publicado, bloqueando novas vendas e estornando integralmente os pedidos pagos
(RN005 e RN006). Utilizada pela rota `/eventos/evento/pesquisa`.

Não possui corpo. Responde 200 sem conteúdo. Recusa com 409 quando o evento não está publicado.

Exemplo:

```
POST /backend/eventos/evento/E1/cancelar

200
```

## F003 - Patrocinadores

A funcionalidade usa apenas as operações padrão que o framework D5 fornece para todo agregado,
sob o caminho `/backend/eventos/patrocinador`: `pesquisa`, `{identificador}/alteracao`, `incluir`,
`{identificador}/alterar` e `{identificador}/excluir`. A desativação e a reativação são
alterações do indicador `ativo`. As regras de negócio recusam a operação com a mensagem
correspondente: 422 para dados inválidos e 409 para conflitos, como duplicidade ou alteração de
um registro inativo.

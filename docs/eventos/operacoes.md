# Operações da API — eventos

Além das operações padrão que o framework D5 fornece para todo agregado
(`GET /backend/eventos/evento/inclusao`, `POST /backend/eventos/evento/incluir`,
`GET /backend/eventos/evento/{identificador}/alteracao`,
`POST /backend/eventos/evento/{identificador}/alterar`,
`GET /backend/eventos/evento/{identificador}/exclusao`,
`POST /backend/eventos/evento/{identificador}/excluir` e
`GET /backend/eventos/evento/pesquisa`), a funcionalidade F001 utiliza as operações a seguir.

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
{ "novaData": "2027-03-20" }
```

Responde 200 sem conteúdo. Recusa com 409 quando o evento não está publicado ou quando a nova data é
anterior ao fim da vigência de algum lote (RN004).

Exemplo de recusa:

```
POST /backend/eventos/evento/E1/reagendar
{ "novaData": "2027-02-01" }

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

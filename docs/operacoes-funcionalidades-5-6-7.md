# Oferta, categoria especial e comunidade

Os caminhos de API abaixo têm o prefixo `/backend`. A sessão e o cabeçalho `X-XSRF-TOKEN` são os mesmos das demais telas do BilhetePass. Os exemplos usam o evento `E1`.

## Oferta de ingressos

A rota `/eventos/evento/E1/oferta` carrega o evento com GET no mesmo caminho. Os POSTs partem dessa base.

| Caminho do POST | Exemplo de corpo |
|---|---|
| `tipos/cadastrar`, `tipos/alterar` | `{"codigo":"VIP","nome":"Camarote"}` |
| `tipos/VIP/excluir` | `{}` |
| `lotes/cadastrar`, `lotes/alterar` | `{"codigoTipo":"VIP","identificador":"L3","nome":"Camarote","quantidade":20,"preco":{"valor":80},"vigencia":{"inicio":"2027-01-01T12:00","fim":"2027-03-10T12:00"}}` |
| `lotes/L3/encerrar`, `lotes/L3/excluir` | `{}` |
| `lotes/redistribuir` | `{"origem":"L1A","destino":"L3","quantidade":5}` |
| `campanhas/cadastrar`, `campanhas/alterar` | `{"codigo":"SHOW10","tipoDesconto":"PERCENTUAL","percentualDesconto":10,"valorDesconto":null,"limiteDeUsos":10,"vigencia":{"inicio":"2027-01-01T12:00","fim":"2027-03-10T12:00"}}` |
| `campanhas/SHOW10/desativar` | `{}` |
| `cortesias/cota`, `cortesias/emitir` | `{"quantidade":2}` e `{"titular":"u"}`, respectivamente |

## Categoria especial

Base `/atendimento/autorizacao-de-categoria-especial`. A pesquisa usa GET `pesquisa?evento=E1`. GET `1/alteracao` traz a referência do comprovante e a decisão. Para reservar, a tela envia a categoria aprovada na seleção do pedido.

| POST | Exemplo |
|---|---|
| `solicitar` | `{"evento":"E1","categoria":"MEIA","comprovante":"protocolo-123"}` |
| `1/aprovar` | `{}` (vigência automática da aprovação ao término do evento) |
| `1/recusar` | `{"motivo":"Documento vencido"}` |

## Comunidade

Base `/comunidade/publicacao`. GET `pesquisa?evento=E1&indicePagina=0&tamanhoPagina=10` lista as publicações visíveis. GET `evento/E1/media` responde, por exemplo, `{"media":4.5}`. Ambos admitem acesso público. Para a sessão atual, GET `evento/E1/participacao` informa `{"equipe":false,"compareceu":true}`; GET `evento/E1/minha-avaliacao` traz a nota, comentário e visibilidade da avaliação do titular.

| POST | Exemplo |
|---|---|
| `evento/E1/perguntar`, `evento/E1/comentar`, `1/editar` | `{"texto":"Qual é o horário de abertura?"}` |
| `1/responder` | `{"texto":"Às 19h","oficial":true}` |
| `evento/E1/avaliar`, `1/revisar-avaliacao` | `{"nota":5,"comentario":"Ótima apresentação"}` |

## Moderação

Base `/comunidade/denuncia`. POST `denunciar` recebe `{"publicacao":"1","motivo":"Revisar conteúdo"}`. GET `pesquisa` lista as denúncias dos eventos da equipe. A análise usa GET `1/alteracao` e GET `1/historico`. POST `1/decidir` recebe, por exemplo, `{"acao":"OCULTAR","motivo":"Conteúdo inadequado"}`; as outras ações são `MANTER` e `RESTAURAR`.

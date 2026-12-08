# Comunicação, repasse financeiro e locação de espaços

Os caminhos abaixo têm o prefixo `/backend`. A sessão e o cabeçalho `X-XSRF-TOKEN` são os mesmos das demais telas. Usuários de demonstração: `a` (administrador e organizador do evento `E1`, `E2` e `E3`) e `u` (comprador). A senha é igual ao usuário.

## Comunicação (`/comunicacao`)

| Operação | Caminho | Corpo de exemplo |
|---|---|---|
| Enviar ao lote | POST `comunicado/enviar-por-lote` | `{"evento":"E1","lote":"L1A","assunto":"Portões","texto":"Abrem às 18h","opcoes":[]}` |
| Enviar aos seguidores | POST `comunicado/enviar-aos-seguidores` | `{"evento":"E1","assunto":"Novo show","texto":"Confira","opcoes":["Rock","Jazz"]}` |
| Votar na enquete | POST `comunicado/1/votar` | `{"opcao":0}` |
| Consultar | GET `comunicado/pesquisa`, GET `comunicado/1/detalhe` | |
| Listar organizadores | GET `seguimento/organizadores` | |
| Seguir, deixar de seguir | POST `seguimento/seguir`, `seguimento/deixar-de-seguir` | `{"organizador":"a"}` |

Na demonstração, `u` já segue `a` e recebeu o comunicado `1` com enquete.

## Repasse financeiro (`/financeiro/repasse`)

| Operação | Caminho | Corpo de exemplo |
|---|---|---|
| Eventos da equipe com arrecadação | GET `eventos` | |
| Solicitar | POST `solicitar` | `{"evento":"E3","chavePix":"a@exemplo.com"}` |
| Pagar (gateway simulado) | POST `1/pagar` | `{}` |
| Recusar | POST `1/recusar` | `{"motivo":"Chave PIX divergente"}` |
| Consultar | GET `pesquisa` | |

O evento `E3` já terminou e tem R$ 200,00 em vendas aprovadas, então o repasse do exemplo resulta em taxa de R$ 20,00 e líquido de R$ 180,00.

## Locação de espaços (`/espacos/locacao`)

| Operação | Caminho | Corpo de exemplo |
|---|---|---|
| Catálogo | GET `espacos` | |
| Solicitar | POST `solicitar` | `{"espaco":"ESP1","finalidade":"Show beneficente","publico":200,"inicio":"2027-03-20T18:00","fim":"2027-03-20T22:00"}` |
| Pagar (gateway simulado) | POST `1/pagar` | `{"forma":"PIX"}` |
| Cancelar | POST `1/cancelar` | `{}` |
| Consultar | GET `pesquisa` | |

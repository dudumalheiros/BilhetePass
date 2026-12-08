# Gestão da programação do evento (F003 de eventos)

Os caminhos abaixo têm o prefixo `/backend/eventos/programacao-do-evento`. A sessão e o cabeçalho `X-XSRF-TOKEN` são os mesmos das demais telas. Usuários de demonstração: `a` (organizador dos eventos `E1`, `E2` e `E3`) e `u` (participante). A senha é igual ao usuário. O evento `E1` acontece em 15/03/2027, das 20h às 2h.

| Operação | Quem pode | Caminho | Corpo de exemplo |
|---|---|---|---|
| Abrir o rascunho | Organizador responsável | GET `E1/rascunho` | |
| Salvar o rascunho | Organizador responsável | POST `E1/salvar` | ver abaixo |
| Publicar o rascunho | Organizador responsável | POST `E1/publicar` | `{}` |
| Programação publicada | Qualquer visitante, sem login | GET `E1/publicada` | |

Corpo de exemplo de `salvar` (a mesma forma é devolvida por `rascunho`):

```json
{
  "palcos": ["Azul", "Verde"],
  "apresentacoes": [
    {"codigo": "SOL", "nome": "Sol", "palco": "Azul", "inicio": "2027-03-15T20:00:00", "fim": "2027-03-15T21:00:00", "cancelada": false},
    {"codigo": "LUA", "nome": "Lua", "palco": "Verde", "inicio": "2027-03-15T22:00:00", "fim": "2027-03-15T23:00:00", "cancelada": false}
  ]
}
```

Resposta de `publicada` depois de publicar o rascunho acima (sempre em ordem cronológica):

```json
[
  {"codigo": "SOL", "nome": "Sol", "palco": "Azul", "inicio": "2027-03-15T20:00:00", "fim": "2027-03-15T21:00:00", "cancelada": false},
  {"codigo": "LUA", "nome": "Lua", "palco": "Verde", "inicio": "2027-03-15T22:00:00", "fim": "2027-03-15T23:00:00", "cancelada": false}
]
```

- Antes da primeira publicação, `publicada` responde `[]`. Salvar o rascunho não altera a versão publicada; publicar substitui toda a grade de uma vez.
- Para tirar uma atração já publicada, envie-a com `"cancelada": true`: ela continua na lista pública e seu horário fica livre. Mantenha o `codigo` ao editar uma atração.
- Respostas de erro, no formato `{"mensagem": "..."}`: 401 sem login (exceto `publicada`); 403 para quem não organiza o evento; 404 para evento inexistente, ou para `publicar` antes de salvar um rascunho; 422 para conflito de horário no mesmo palco, palco inexistente, código repetido, atração fora do horário atual do evento ou atração publicada retirada sem cancelamento.

## Telas

- Organizador: rota `/eventos/programacao-do-evento/E1/rascunho`, aberta pelo link **Programação** na lista de eventos. Carrega `GET E1/rascunho`, `GET E1/publicada` e os dados do evento (`GET /backend/eventos/evento/E1/oferta`). **Salvar rascunho** chama `POST E1/salvar`; **Publicar** chama `POST E1/salvar` e, em seguida, `POST E1/publicar`.
- Participante: a programação publicada aparece no cartão do evento em **Comprar ingressos** (`/vendas/pedido/comprar?evento=E1`), carregada por `GET E1/publicada` assim que o evento é escolhido, sem filtros nem botão de consulta.

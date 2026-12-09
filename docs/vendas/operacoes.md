# Operações de vendas (backend)

Prefixo de todas as rotas: `/backend`. Autenticação e CSRF como nas demais funcionalidades.

## Pedido — `/vendas/pedido`

| Método e rota | O que faz | Quem |
|---|---|---|
| `GET evento/{evento}/lotes` | Lotes do evento com preço, vigência e unidades livres | autenticado |
| `POST reservar` | Reserva ingressos. Corpo: `{"selecoes":[{"lote","quantidade","categoria"?}]}`. Devolve `{"identificador"}` | usuário |
| `POST {id}/titular` | Informa o titular de um ingresso (numeração a partir de 1). Corpo: `{"ingresso","nome","contato"}` | comprador |
| `POST {id}/cupom` | Aplica cupom. Corpo: `{"codigo"}` | comprador |
| `POST {id}/pagar-cartao` | Envia o pagamento com cartão para aprovação | comprador |
| `POST {id}/gerar-pix` | Gera a cobrança PIX | comprador |
| `POST {id}/simulacao/cartao-aprovado` · `cartao-recusado` · `pix-confirmado` | Simula o retorno do gateway de pagamento | comprador do pedido ou administrador |
| `GET {id}/visualizacao` | Pedido completo com ingressos, total, vencimento e autorizações | comprador ou administrador |
| `GET pesquisa` | Lista paginada (filtros `comprador`, `evento`, `situacao`) | comprador vê só os próprios; administrador vê todos |

### Ingresso emitido (F002)

| Método e rota | O que faz | Quem |
|---|---|---|
| `GET meus-ingressos` | Ingressos emitidos que o usuário comprou ou dos quais é titular (identificado pelo e-mail) | autenticado |
| `GET {id}/ingressos/{n}` | Ingresso com código de validação, situação e histórico de check-in | comprador ou titular do ingresso |
| `POST {id}/ingressos/{n}/corrigir-titular` | Corrige nome e e-mail do titular, preservando o código. Corpo: `{"nome","contato"}` | comprador |
| `POST {id}/ingressos/{n}/transferir` | Passa o ingresso a novo titular e troca o código. Corpo: `{"nome","contato"}` | comprador |
| `POST {id}/ingressos/{n}/cancelar` | Cancela o ingresso, devolve a unidade ao lote e oferece a vaga à fila | comprador |
| `GET evento/{evento}/participantes` | Ingressos do evento, sem código, para conferência | equipe do evento |
| `POST checkin` | Registra a entrada. Corpo: `{"codigo"}` | equipe do evento |
| `POST checkin/reverter` | Reverte o check-in, preservando o registro. Corpo: `{"codigo","confirmado"}` | equipe do evento |

Regras de tempo: correção, transferência e cancelamento são recusados depois do início do evento. A portaria abre 2 horas antes do início e fecha no término. A equipe de entrada é a equipe do evento já vinculada no atendimento (`EQU_EQUIPE`).

Titular: nos ambientes de demonstração o e-mail do usuário é derivado do login (`<login>@exemplo.com`, propriedade `bilhetepass.usuarios.dominio-email`).

## Fila de espera — `/vendas/fila-espera`

| Método e rota | O que faz | Quem |
|---|---|---|
| `POST entrar` | Entra na fila de um lote esgotado. Corpo: `{"lote"}`. Devolve `{"identificador"}` | usuário |
| `GET {id}/posicao` | Posição atual na fila | dono da entrada |
| `POST {id}/aceitar` | Aceita a oferta e devolve o `identificador` do pedido reservado | dono da entrada |
| `POST {id}/recusar` | Recusa a oferta e passa a vaga adiante | dono da entrada |
| `POST {id}/sair` | Sai da fila, aguardando ou com oferta pendente; se havia oferta, a vaga passa ao próximo | dono da entrada |
| `GET pesquisa` | Lista paginada (filtros `comprador`, `lote`, `situacao`) | dono vê só as próprias; administrador vê todas |

## Operações do sistema

- **Gateway de pagamento:** a aprovação, a recusa e a confirmação do PIX exigem autorização de administrador no domínio. As rotas `simulacao/*` conferem que quem chama é o comprador (ou administrador) e executam a operação com a identidade `sistema`. Em produção seriam substituídas por um webhook autenticado do gateway.
- **Expiração (RN004 e RN015):** a cada 30 s (`bilhetepass.vendas.expiracao.intervalo-ms`) o sistema expira as reservas vencidas, oferta a vaga liberada ao primeiro da fila e expira as ofertas sem resposta, passando a vaga adiante. Cada item roda na própria transação.

## Dados de demonstração

Os lotes do evento E1 em `data.sql` passaram a vigorar desde 2026-01-01 para que a compra possa ser demonstrada com o relógio real.

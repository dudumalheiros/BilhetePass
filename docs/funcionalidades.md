# Funcionalidades do BilhetePass

Guia de divisão do trabalho. O escopo de referência é o PDF "Fluxos e
funcionalidades"; o `docs/historias.md` está desatualizado em relação a ele.

Cada integrante entrega **2 funcionalidades difíceis**, juntando as pequenas em
funcionalidades completas. A dificuldade abaixo é uma estimativa e deve ser
confirmada com o professor.

| # | Funcionalidade | Escopo | Subdomínio | Responsável | Status |
|---|---|---|---|---|---|
| 1 | Gestão de eventos | Cadastro, alteração, publicação, reagendamento, cancelamento e exclusão de eventos | eventos (F001) | Eduardo Malheiros | Especificada |
| 2 | Central de atendimento | Chamados e solicitações de reembolso, com decisão da equipe | atendimento (F001) | Eduardo Malheiros | Especificada |
| 3 | Compra de ingressos | Seleção, reserva, titulares, cupom, pagamento por cartão ou PIX, emissão e fila de espera | vendas (F001) | Caio Fonseca | Especificada |
| 4 | Gestão do ingresso emitido | Consultar o QR, editar titular, transferir, cancelar o ingresso e check-in na portaria (validar, negar, reverter) | vendas (F002) | Caio Fonseca | Especificada |
| 5 | Oferta de ingressos | Tipos de ingresso, lotes, redistribuição de saldo, cupons e cortesias | eventos (F002) | A definir | A especificar |
| 6 | Categoria especial | Comprovação, autorização e validade da categoria, como a meia-entrada | atendimento (F002) | A definir | A especificar |
| 7 | Comunidade e moderação | Perguntas públicas, avaliações, denúncias e moderação | A definir (subdomínio novo?) | A definir | A especificar |
| 8 | Comunicação | Comunicados por lote, enquetes e seguidores do organizador | A definir (subdomínio novo?) | A definir | A especificar |

Lucas Souto e George Filho dividem as funcionalidades 5 a 8, duas para cada um.

## Pendências

- [ ] Definir o responsável pelas funcionalidades 5 a 8.
- [ ] Decidir onde ficam as funcionalidades 7 e 8. Um subdomínio novo altera o
  `pom.xml` da raiz e precisa ser combinado com todos antes.
- [ ] Funcionalidades 5 e 6 ficam em eventos e atendimento, módulos já usados pelo
  Eduardo. Combinar a divisão para evitar conflitos.
- [ ] Confirmar com o professor a dificuldade das funcionalidades 5 a 8.
- [ ] Atualizar ou remover o `docs/historias.md`, que segue outro escopo.

## Fora do escopo do PDF

Locação de espaços, repasse financeiro, lotação em tempo real e descoberta de
eventos aparecem apenas no `docs/historias.md`. Não fazem parte do escopo
atual.

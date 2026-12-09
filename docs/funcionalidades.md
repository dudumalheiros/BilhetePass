# Funcionalidades do BilhetePass

Guia de divisão do trabalho. O escopo de referência é o PDF "Fluxos e
funcionalidades"; o `docs/historias.md` está desatualizado em relação a ele.

Cada integrante entrega **2 funcionalidades difíceis**, juntando as pequenas em
funcionalidades completas. A dificuldade abaixo é uma estimativa e deve ser
confirmada com o professor.

| # | Funcionalidade | Escopo | Subdomínio | Responsável | Status |
|---|---|---|---|---|---|
| 1 | Gestão de eventos | Cadastro, alteração, publicação, reagendamento, cancelamento e exclusão de eventos | eventos (F001) | Eduardo Malheiros | Concluída |
| 2 | Central de atendimento | Chamados e solicitações de reembolso, com decisão da equipe | atendimento (F001) | Eduardo Malheiros | Concluída |
| 3 | Compra de ingressos | Seleção, reserva, titulares, cupom, pagamento por cartão ou PIX, emissão e fila de espera | vendas (F001) | Caio Fonseca | Concluída |
| 4 | Gestão do ingresso emitido | Consultar o QR, editar titular, transferir, cancelar o ingresso e check-in na portaria (validar, negar, reverter) | vendas (F002) | Caio Fonseca | Concluída |
| 5 | Oferta de ingressos | Tipos de ingresso, lotes, redistribuição de saldo, cupons e cortesias | eventos (F002) | A definir | Concluída |
| 6 | Categoria especial | Comprovação, autorização e validade da categoria, como a meia-entrada | atendimento (F002) | A definir | Concluída |
| 7 | Comunidade e moderação | Perguntas públicas, avaliações, denúncias e moderação | comunidade (F001) | A definir | Concluída |
| 8 | Comunicação | Comunicados por lote, enquetes e seguidores do organizador | comunicacao (F001) | A definir | Implementada, aguardando validação |
| 9 | Repasse financeiro | Solicitação, cálculo com taxa de serviço, análise e pagamento simulado do repasse ao organizador | financeiro (F001) | A definir | Implementada, aguardando validação |
| 10 | Locação de espaços | Reserva de espaço com conflito de agenda, pagamento simulado, cancelamento e reembolso | espacos (F001) | A definir | Implementada, aguardando validação |
| 11 | Gestão da programação do evento | Grade de atrações por palco, validação de horários, publicação e alterações | eventos (F003) | A definir | A desenvolver |
| 12 | Modelos de resposta | Cadastro de respostas prontas da equipe de atendimento, com título único e desativação (complementar, fora da avaliação) | atendimento (F003) | Eduardo Malheiros | Concluída |
| 13 | Patrocinadores | Cadastro de patrocinadores com CNPJ válido e único, cota e site (complementar, fora da avaliação) | eventos (F004) | Eduardo Malheiros | Concluída |

Lucas Souto e George Filho dividem as funcionalidades 5 a 8, duas para cada um.

## Pendências

- [x] As funcionalidades 12 e 13 ficam como complemento das funcionalidades 1 e 2 do Eduardo, sem
  vídeo e fora da avaliação; as funcionalidades avaliadas do Eduardo são as 1 e 2, validadas com o professor.
- [ ] Definir o responsável pelas funcionalidades 5 a 8.
- [x] A funcionalidade 8 ficou no subdomínio novo `comunicacao`, e as funcionalidades 9 e 10 nos
  subdomínios novos `financeiro` e `espacos`. Os três alteram o `pom.xml` da raiz e precisam ser
  combinados com todos.
- [ ] Confirmar com o professor as funcionalidades 9 e 10, que não constavam do escopo original.
- [ ] Funcionalidades 5 e 6 ficam em eventos e atendimento, módulos já usados pelo
  Eduardo. Combinar a divisão para evitar conflitos.
- [ ] Confirmar com o professor a dificuldade das funcionalidades 5 a 8.
- [ ] Atualizar ou remover o `docs/historias.md`, que segue outro escopo.

## Fora do escopo do PDF

Locação de espaços, repasse financeiro, lotação em tempo real e descoberta de
eventos aparecem apenas no `docs/historias.md`. Não fazem parte do escopo
atual.

# language: pt
Funcionalidade: Administrar a oferta de ingressos

  Contexto:
    Dado que Lia organiza o evento Jazz em um local com capacidade para 100 pessoas

  @RN001
  Cenário: Cadastrar um lote para um tipo de ingresso
    Dado que Lia cadastrou o tipo Pista no Jazz
    Quando Lia adiciona ao tipo Pista o lote A com 30 vagas a R$ 50 e vendas de 1 a 10 de março
    Então a consulta da oferta do Jazz exibe o lote A em Pista com os valores informados

  @RN001
  Cenário: Impedir alteração por organizador de outro evento
    Dado que Rui organiza apenas o evento Rock e o lote A do Jazz tem 30 vagas
    Quando Rui tenta alterar a quantidade do lote A para 40
    Então a alteração é recusada e o lote continua com 30 vagas

  @RN001
  Cenário: Recusar período de venda vazio
    Dado que o tipo Pista existe no Jazz
    Quando Lia tenta criar um lote cujo início e fim de venda são o mesmo instante
    Então o lote não é cadastrado

  @RN002
  Cenário: Preservar lugares comprometidos
    Dado que o lote A tem 20 vagas, das quais 8 estão vendidas, 5 reservadas e 2 em ofertas vigentes da fila
    Quando Lia tenta reduzir a quantidade para 14
    Então a redução é recusada e o lote mantém as 20 vagas

  @RN002
  Cenário: Respeitar a capacidade do local
    Dado que os lotes do Jazz somam 90 vagas
    Quando Lia tenta acrescentar um lote de 11 vagas
    Então o novo lote é recusado e a oferta continua em 90 vagas

  @RN003
  Cenário: Encerrar vendas preservando reserva vigente
    Dado que o lote A tem uma reserva válida até as 15h e ainda possui vagas livres
    Quando Lia encerra o lote A às 14h50
    Então novas reservas são recusadas e a reserva anterior permanece válida até as 15h

  @RN003
  Cenário: Preservar lote com histórico
    Dado que o lote A possui uma reserva já expirada
    Quando Lia tenta excluir o lote A
    Então a exclusão é recusada e o lote continua consultável

  @RN003
  Cenário: Excluir lote sem movimentação
    Dado que o único lote do tipo Pista nunca teve movimentação
    Quando Lia exclui esse lote
    Então o tipo Pista fica sem lotes e pode ser excluído

  @RN003
  Cenário: Preservar tipo com lote
    Dado que o tipo Pista contém o lote A
    Quando Lia tenta excluir o tipo Pista
    Então o tipo e o lote continuam cadastrados

  @RN004
  Cenário: Mover exatamente o saldo livre
    Dado que o lote A tem 30 vagas, 20 comprometidas, e o lote B tem 40 vagas no Jazz
    Quando Lia transfere 10 vagas do lote A para o B
    Então o lote A fica com 20 vagas e o B com 50

  @RN004
  Cenário: Recusar transferência acima do saldo livre
    Dado que o lote A tem 30 vagas, 20 comprometidas, e o lote B tem 40 vagas no Jazz
    Quando Lia tenta transferir 11 vagas do lote A para o B
    Então o lote A mantém 30 vagas e o B mantém 40

  @RN005
  Cenário: Impedir código duplicado no evento
    Dado que o Jazz já possui a campanha JAZZ10 com desconto de 10%
    Quando Lia tenta cadastrar no Jazz outra campanha JAZZ10 com desconto de R$ 5
    Então somente a campanha original de 10% é encontrada

  @RN005
  Cenário: Preservar utilizações anteriores
    Dado que JAZZ10 tem limite de 10 usos e já foi usado 4 vezes
    Quando Lia tenta reduzir o limite para 3
    Então o limite continua em 10 e os 4 usos são preservados

  @RN005
  Cenário: Desativar campanha utilizada
    Dado que a campanha JAZZ10 teve 4 usos
    Quando Lia desativa a campanha
    Então a campanha deixa de aceitar novos usos e conserva os 4 anteriores

  @RN006
  Cenário: Aplicar desconto do evento
    Dado que há um pedido do Jazz de R$ 80 e um cupom vigente e ativo do Jazz de 10% com usos disponíveis
    Quando o comprador aplica esse cupom ao pedido
    Então o total do pedido passa a R$ 72

  @RN006
  Cenário: Recusar cupom de outro evento
    Dado que um pedido do Jazz totaliza R$ 80 e o cupom ROCK10 tem 3 usos disponíveis exclusivamente no Rock
    Quando o comprador tenta aplicar ROCK10 ao pedido
    Então o total permanece em R$ 80 e o cupom conserva os 3 usos

  @RN007
  Cenário: Emitir cortesia na última vaga
    Dado que há uma vaga disponível no Jazz e duas cortesias na cota
    Quando Lia emite uma cortesia para Ana
    Então Ana recebe um ingresso gratuito do Jazz, a cota passa a uma cortesia e as vagas disponíveis passam a zero

  @RN007
  Cenário: Recusar cortesia sem capacidade
    Dado que o Jazz tem duas cortesias na cota e nenhuma vaga disponível
    Quando Lia tenta emitir uma cortesia para Ana
    Então nenhum ingresso é emitido e a cota permanece em duas cortesias

  @RN007
  Cenário: Recusar cortesia sem cota
    Dado que o Jazz tem três vagas disponíveis e cota de cortesias esgotada
    Quando Lia tenta emitir uma cortesia para Ana
    Então nenhum ingresso é emitido e as três vagas permanecem disponíveis

  @RN005
  Cenário: Recusar cupom que vence depois do término do evento
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    Quando Lia tenta cadastrar a campanha JAZZ10 válida até 15 de março
    Então o Jazz não possui campanhas

  @RN005
  Cenário: Recusar cupom que começa antes do período de vendas
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    Quando Lia tenta cadastrar a campanha JAZZ10 válida a partir de 28 de fevereiro
    Então o Jazz não possui campanhas

  @RN005
  Cenário: Aceitar cupom que vence no término do evento
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    Quando Lia cadastra a campanha JAZZ10 válida de 1 a 14 de março
    Então a campanha JAZZ10 é cadastrada

  @RN005
  Cenário: Recusar edição que leva a validade para fora do período de vendas
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    E que o Jazz já possui a campanha JAZZ10 com desconto de 10%
    Quando Lia tenta alterar a campanha JAZZ10 para valer até 15 de março
    Então a campanha JAZZ10 continua válida até 10 de março

  @RN007
  Cenário: Recusar cortesia para o próprio organizador
    Dado que há uma vaga disponível no Jazz e duas cortesias na cota
    Quando Lia tenta emitir uma cortesia para si mesma
    Então nenhum ingresso é emitido e a cota permanece em duas cortesias

  @RN005
  Cenário: Campanha sem período vale durante todo o período de vendas
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    Quando Lia cadastra a campanha JAZZ10 sem informar o período
    Então a campanha JAZZ10 vale de 1 a 10 de março

  @RN005
  Cenário: Campanha com apenas o início vale até o fim das vendas
    Dado que o Jazz vende o lote A de 1 a 10 de março e termina em 14 de março
    Quando Lia cadastra a campanha JAZZ10 informando apenas o início em 5 de março
    Então a campanha JAZZ10 vale de 5 a 10 de março

  @RN005
  Cenário: Campanha sem período exige lotes cadastrados
    Então a campanha sem período é recusada porque o Jazz ainda não tem lotes

# language: pt
Funcionalidade: Conceder autorização de categoria especial por evento

  Contexto:
    Dado que Jazz e Rock oferecem meia-entrada mediante comprovação

  @RN001
  Cenário: Enviar comprovação completa
    Dado que Ana selecionou meia-entrada no Jazz e anexou seu comprovante
    Quando Ana envia a solicitação
    Então a solicitação de Ana para meia-entrada no Jazz entra em análise

  @RN001
  Cenário: Exigir o evento
    Dado que Ana selecionou meia-entrada e anexou seu comprovante sem escolher evento
    Quando Ana tenta enviar a solicitação
    Então nenhuma solicitação entra em análise

  @RN001
  Cenário: Exigir o comprovante
    Dado que Ana selecionou meia-entrada no Jazz sem anexar comprovação
    Quando Ana tenta enviar a solicitação
    Então nenhuma solicitação entra em análise

  @RN001
  Cenário: Exigir a categoria
    Dado que Ana selecionou Jazz e anexou seu comprovante sem escolher categoria
    Quando Ana tenta enviar a solicitação
    Então nenhuma solicitação entra em análise

  @RN002
  Cenário: Restringir consulta do comprador
    Dado que Ana possui uma solicitação em análise no Jazz
    Quando Bruno tenta consultar a solicitação de Ana como comprador
    Então Bruno não obtém os dados da solicitação nem o comprovante

  @RN002
  Cenário: Consultar a própria decisão
    Dado que Ana tem meia-entrada aprovada para o Jazz com vencimento às 18h de 10 de março
    Quando Ana consulta sua solicitação
    Então ela vê o evento Jazz, a categoria meia-entrada, a aprovação e esse vencimento

  @RN003
  Cenário: Registrar aprovação da equipe
    Dado que a solicitação de Ana para meia-entrada no Jazz está em análise sob responsabilidade de Lia
    Quando Lia aprova a solicitação para o período de 1 a 10 de março
    Então a decisão identifica Lia e autoriza Ana para meia-entrada no Jazz pelo período aprovado

  @RN003
  Cenário: Registrar recusa e motivo
    Dado que Lia pode analisar o comprovante de Ana para o Jazz
    Quando Lia recusa a comprovação pelo motivo documento ilegível
    Então Ana pode consultar a recusa e o motivo documento ilegível

  @RN003
  Cenário: Preservar decisão concluída
    Dado que Lia já recusou a solicitação de Ana para o Jazz
    Quando outro atendente autorizado tenta aprovar a mesma solicitação
    Então a solicitação conserva a recusa e Lia como responsável

  @RN003
  Cenário: Bloquear decisão por comprador
    Dado que a comprovação de Ana está em análise
    Quando Ana tenta aprovar sua própria solicitação como compradora
    Então a solicitação permanece em análise sem autorização concedida

  @RN004
  Cenário: Expirar no instante de vencimento
    Dado que a autorização de Ana para meia-entrada no Jazz vence em 10 de março às 18h
    Quando Ana tenta uma nova reserva dessa categoria nesse evento exatamente às 18h
    Então a reserva é recusada por falta de autorização vigente

  @RN004
  Cenário: Reapresentar comprovante
    Dado que a solicitação anterior de Ana para o Jazz foi recusada
    Quando Ana envia uma nova comprovação completa para o Jazz
    Então a nova solicitação entra em análise e a recusa anterior permanece no histórico

  @RN005
  Cenário: Usar autorização somente no evento aprovado
    Dado que Ana tem autorização vigente para meia-entrada no Jazz e o Rock tem vagas livres
    Quando Ana tenta reservar meia-entrada no Rock usando sua autorização do Jazz
    Então a reserva é recusada e o saldo do Rock é preservado

  @RN005
  Cenário: Reservar no evento autorizado
    Dado que Ana tem autorização vigente para meia-entrada no Jazz e o lote vigente do evento publicado tem uma vaga livre
    Quando Ana reserva uma meia-entrada nesse lote
    Então a reserva é aceita e consome a vaga livre

  @RN005
  Cenário: Conceder autorização sem consumir vaga
    Dado que o Jazz possui três vagas livres e Ana aguarda decisão
    Quando a equipe aprova a solicitação de Ana
    Então o Jazz mantém as três vagas e Ana não recebe ingresso nem cupom

  Cenário: Organizador atua apenas na análise
    Então o organizador não consegue enviar uma solicitação

  @RN001
  Cenário: Recusar solicitação para evento encerrado
    Dado que o Jazz já terminou
    Então a solicitação é recusada com a mensagem "O evento já terminou: não é possível solicitar categoria especial"

  @RN001
  Cenário: Aceitar somente meia-entrada
    Dado que Ana escolheu a categoria "Idoso" no Jazz
    Então a solicitação é recusada com a mensagem "A categoria especial disponível é somente a meia-entrada"

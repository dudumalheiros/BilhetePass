# language: pt
Funcionalidade: Locar espaços para eventos

  Contexto:
    Dado que o Teatro Central comporta 300 pessoas e custa R$ 100 por hora
    E que hoje é 10 de março de 2027 às 15h

  @RN001
  Cenário: Solicitar locação com antecedência
    Quando Ana solicita o Teatro Central para 200 pessoas em 20 de março das 18h às 22h
    Então a locação fica aguardando pagamento em nome de Ana

  @RN001
  Cenário: Recusar público acima da capacidade
    Quando Ana solicita o Teatro Central para 400 pessoas em 20 de março das 18h às 22h
    Então a solicitação é recusada porque o público excede a capacidade

  @RN001
  Cenário: Recusar solicitação sem antecedência mínima
    Quando Ana solicita o Teatro Central para 100 pessoas em 11 de março das 18h às 22h
    Então a solicitação é recusada porque falta antecedência

  @RN001
  Cenário: Recusar locação de uma hora
    Quando Ana solicita o Teatro Central para 100 pessoas em 20 de março das 18h às 19h
    Então a solicitação é recusada porque a duração é inválida

  @RN002
  Cenário: Calcular o valor pelas horas cobradas
    Quando Ana solicita o Teatro Central para 200 pessoas em 20 de março das 18h às 22h
    Então o valor da locação é de 400 reais

  @RN003
  Cenário: Recusar período já confirmado para outra pessoa
    Dado que o Teatro Central já está reservado em 20 de março das 18h às 22h
    Quando Ana solicita o Teatro Central para 200 pessoas em 20 de março das 20h às 23h
    Então a solicitação é recusada porque o espaço está reservado

  @RN004
  Cenário: Pagar a locação pelo gateway simulado
    Dado que Ana solicitou o Teatro Central em 20 de março das 18h às 22h
    Quando Ana paga a locação por PIX
    Então a locação fica confirmada com o protocolo "PAG-0001"

  @RN004
  Cenário: Recusar pagamento após o prazo
    Dado que Ana solicitou o Teatro Central em 20 de março das 18h às 22h
    E que se passaram 31 minutos
    Quando Ana paga a locação por PIX
    Então o pagamento é recusado porque o prazo expirou

  @RN004
  Cenário: Recusar pagamento por outra pessoa
    Dado que Ana solicitou o Teatro Central em 20 de março das 18h às 22h
    Quando Bruno tenta pagar a locação por PIX
    Então o pagamento é recusado por falta de autorização

  @RN005
  Cenário: Cancelar com reembolso total
    Dado que Ana confirmou o Teatro Central em 20 de março das 18h às 22h
    Quando Ana cancela a locação com 10 dias de antecedência
    Então a locação é cancelada com reembolso de 400 reais

  @RN005
  Cenário: Cancelar com reembolso parcial
    Dado que Ana confirmou o Teatro Central em 20 de março das 18h às 22h
    Quando Ana cancela a locação com 5 dias de antecedência
    Então a locação é cancelada com reembolso de 200 reais

  @RN005
  Cenário: Cancelar sem reembolso
    Dado que Ana confirmou o Teatro Central em 20 de março das 18h às 22h
    Quando Ana cancela a locação com 1 dia de antecedência
    Então a locação é cancelada com reembolso de 0 reais

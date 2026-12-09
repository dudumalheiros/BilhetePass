# language: pt
Funcionalidade: Repassar a arrecadação do evento ao organizador

  Contexto:
    Dado que Lia integra a equipe do evento Jazz, encerrado há 5 dias, com R$ 1.000,00 arrecadados
    E que Ada é a administradora financeira

  @RN001
  Cenário: Solicitar o repasse depois da carência
    Quando Lia solicita o repasse do Jazz para a chave PIX "lia@exemplo.com"
    Então o repasse fica solicitado em nome de Lia

  @RN001
  Cenário: Recusar solicitação de quem não integra a equipe
    Quando Rui, que não integra a equipe, solicita o repasse do Jazz
    Então a solicitação é recusada por falta de autorização

  @RN001
  Cenário: Recusar solicitação antes do fim da carência
    Dado que o Jazz terminou há 2 dias
    Quando Lia solicita o repasse do Jazz para a chave PIX "lia@exemplo.com"
    Então a solicitação é recusada porque a carência de 3 dias não terminou

  @RN002
  Cenário: Descontar a taxa de serviço
    Quando Lia solicita o repasse do Jazz para a chave PIX "lia@exemplo.com"
    Então o repasse apresenta bruto de 1000, taxa de 100 e líquido de 900

  @RN002
  Cenário: Recusar repasse de evento sem arrecadação
    Dado que o Jazz não teve vendas aprovadas
    Quando Lia solicita o repasse do Jazz para a chave PIX "lia@exemplo.com"
    Então a solicitação é recusada porque não há arrecadação

  @RN003
  Cenário: Um repasse ativo por evento
    Dado que Lia já solicitou o repasse do Jazz
    Quando Lia solicita novamente o repasse do Jazz
    Então a solicitação é recusada porque já existe repasse ativo

  @RN004
  Cenário: Pagar o repasse pelo gateway simulado
    Dado que Lia já solicitou o repasse do Jazz
    Quando Ada paga o repasse
    Então o repasse fica pago com o protocolo "SIM-0001" e o valor líquido é transferido

  @RN004
  Cenário: Recusar pagamento por quem não é administrador
    Dado que Lia já solicitou o repasse do Jazz
    Quando Lia tenta pagar o próprio repasse
    Então a análise é recusada por falta de autorização

  @RN005
  Cenário: Recusar o repasse com motivo
    Dado que Lia já solicitou o repasse do Jazz
    Quando Ada recusa o repasse com o motivo "Chave PIX divergente"
    Então o repasse fica recusado com o motivo "Chave PIX divergente"

  @RN005
  Cenário: Solicitar novamente após recusa
    Dado que Lia já solicitou o repasse do Jazz
    E que Ada recusou o repasse com o motivo "Chave PIX divergente"
    Quando Lia solicita o repasse do Jazz para a chave PIX "outra@exemplo.com"
    Então o repasse fica solicitado em nome de Lia

  @RN005
  Cenário: Não analisar duas vezes o mesmo repasse
    Dado que Lia já solicitou o repasse do Jazz
    E que Ada pagou o repasse
    Quando Ada tenta recusar o repasse pago
    Então a análise é recusada porque o repasse já foi analisado

  @RN006
  Cenário: Administradora da equipe não analisa o próprio repasse
    Dado que Lia já solicitou o repasse do Jazz
    Quando Lia, mesmo sendo administradora, tenta pagar o próprio repasse
    Então a análise é recusada por falta de autorização

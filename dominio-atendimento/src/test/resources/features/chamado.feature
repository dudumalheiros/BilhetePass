# language: pt
Funcionalidade: Gerenciar chamados de atendimento
  Para resolver dúvidas e solicitações de reembolso dos compradores
  Como comprador e como atendente
  Quero abrir, buscar, responder, encerrar e decidir chamados,
  respeitando as regras de vínculo com o pedido, de autorização e de cálculo do reembolso

  Contexto:
    Dado que hoje é "2027-01-10"
    E que não existe nenhum chamado cadastrado
    E que existe o evento "E1" na data "2027-03-15"
    E que existe o pedido pago "P1" de valor "160.00" do comprador "ana" no evento "E1"

  # RN001 - Chamado vinculado a um pedido do próprio comprador
  Cenário: Abrir um chamado de dúvida sobre o próprio pedido
    Dado que sou o comprador "ana"
    Quando eu abro o chamado "C1" de tipo "dúvida" sobre o pedido "P1" com o texto "Posso transferir o ingresso?"
    Então o chamado é aberto com sucesso
    E o chamado de identificador "C1" passa a existir
    E o chamado de identificador "C1" está na situação "aberto"

  Cenário: Não é possível abrir um chamado sobre o pedido de outro comprador
    Dado que sou o comprador "bruno"
    Quando eu tento abrir o chamado "C1" de tipo "dúvida" sobre o pedido "P1" com o texto "Posso transferir o ingresso?"
    Então a abertura é rejeitada porque o pedido "P1" não pertence ao comprador "bruno"

  Cenário: Não é possível abrir um chamado sobre um pedido inexistente
    Dado que sou o comprador "ana"
    Quando eu tento abrir o chamado "C1" de tipo "dúvida" sobre o pedido "P9" com o texto "Posso transferir o ingresso?"
    Então a abertura é rejeitada porque não existe pedido com o identificador "P9"

  Cenário: Não é possível buscar o chamado de outro comprador
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou o comprador "bruno"
    Quando eu tento buscar o chamado de identificador "C1"
    Então a busca é rejeitada por falta de autorização

  Cenário: Buscar o próprio chamado
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou o comprador "ana"
    Quando eu busco o chamado de identificador "C1"
    Então o chamado encontrado tem tipo "dúvida" e situação "aberto"

  # RN002 - Resposta restrita à equipe vinculada ao evento
  Cenário: Responder a um chamado como atendente do evento
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu respondo o chamado "C1" com o texto "A transferência pode ser feita até 24h antes"
    Então a resposta é registrada com sucesso
    E o chamado de identificador "C1" está na situação "respondido"

  Cenário: Não é possível responder a um chamado sem ser atendente do evento
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E2"
    Quando eu tento responder o chamado "C1" com o texto "A transferência pode ser feita até 24h antes"
    Então a resposta é rejeitada por falta de autorização

  Cenário: Não é possível responder a um chamado como comprador
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou o comprador "ana"
    Quando eu tento responder o chamado "C1" com o texto "A transferência pode ser feita até 24h antes"
    Então a resposta é rejeitada por falta de autorização

  # RN003 - Encerramento do chamado não altera o pedido
  Cenário: Encerrar um chamado registra a resolução sem alterar o pedido
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu encerro o chamado "C1" com a resolução "Dúvida esclarecida"
    Então o encerramento é realizado com sucesso
    E o chamado de identificador "C1" está na situação "encerrado"
    E o chamado de identificador "C1" tem resolução "Dúvida esclarecida"
    E o pedido "P1" continua na situação "pago"
    E o pedido "P1" não tem nenhum estorno

  Cenário: Não é possível encerrar um chamado já encerrado
    Dado que existe o chamado encerrado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu tento encerrar o chamado "C1" com a resolução "Dúvida esclarecida"
    Então o encerramento é rejeitado porque o chamado "C1" já está encerrado

  # RN004 - Reembolso restrito a pedido pago e não cancelado
  Cenário: Abrir um chamado de reembolso sobre um pedido pago
    Dado que sou o comprador "ana"
    Quando eu abro o chamado "C1" de tipo "reembolso" sobre o pedido "P1" com o texto "Não poderei comparecer"
    Então o chamado é aberto com sucesso
    E o chamado de identificador "C1" tem tipo "reembolso"

  Cenário: Não é possível abrir um chamado de reembolso sobre um pedido não pago
    Dado que existe o pedido pendente "P2" de valor "80.00" do comprador "ana" no evento "E1"
    E que sou o comprador "ana"
    Quando eu tento abrir o chamado "C1" de tipo "reembolso" sobre o pedido "P2" com o texto "Não poderei comparecer"
    Então a abertura é rejeitada porque o pedido "P2" não está pago

  Cenário: Não é possível abrir um chamado de reembolso sobre um pedido cancelado
    Dado que existe o pedido cancelado "P3" de valor "80.00" do comprador "ana" no evento "E1"
    E que sou o comprador "ana"
    Quando eu tento abrir o chamado "C1" de tipo "reembolso" sobre o pedido "P3" com o texto "Não poderei comparecer"
    Então a abertura é rejeitada porque o pedido "P3" está cancelado

  Cenário: Não é possível abrir um segundo chamado de reembolso sobre o mesmo pedido em análise
    Dado que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou o comprador "ana"
    Quando eu tento abrir o chamado "C2" de tipo "reembolso" sobre o pedido "P1" com o texto "Reforçando o pedido"
    Então a abertura é rejeitada porque já existe um chamado de reembolso em análise sobre o pedido "P1"

  # RN005 - Valor do reembolso proporcional à proximidade do evento
  Cenário: Aprovar um reembolso a mais de sete dias do evento estorna o valor integral
    Dado que hoje é "2027-03-01"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu aprovo o reembolso do chamado "C1"
    Então o reembolso é aprovado com sucesso
    E o pedido "P1" tem um estorno de "160.00"

  Cenário: Aprovar um reembolso entre sete e dois dias do evento estorna metade do valor
    Dado que hoje é "2027-03-10"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu aprovo o reembolso do chamado "C1"
    Então o reembolso é aprovado com sucesso
    E o pedido "P1" tem um estorno de "80.00"

  Cenário: Aprovar um reembolso a menos de dois dias do evento não estorna nada
    Dado que hoje é "2027-03-14"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu aprovo o reembolso do chamado "C1"
    Então o reembolso é aprovado com sucesso
    E o pedido "P1" tem um estorno de "0.00"

  Cenário: Não é possível aprovar um reembolso sem ser atendente do evento
    Dado que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou o comprador "ana"
    Quando eu tento aprovar o reembolso do chamado "C1"
    Então a decisão é rejeitada por falta de autorização

  Cenário: Não é possível decidir o reembolso de um chamado que não é de reembolso
    Dado que existe o chamado "C1" de tipo "dúvida" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    Quando eu tento aprovar o reembolso do chamado "C1"
    Então a decisão é rejeitada porque o chamado "C1" não é de reembolso

  # RN006 - Estorno único por solicitação aprovada
  Cenário: Aprovar um reembolso invalida os ingressos do pedido
    Dado que hoje é "2027-03-01"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que o pedido "P1" tem os ingressos "I1" e "I2"
    E que sou um atendente do evento "E1"
    Quando eu aprovo o reembolso do chamado "C1"
    Então o ingresso "I1" está inválido
    E o ingresso "I2" está inválido

  Cenário: Aprovar duas vezes o mesmo reembolso não gera novo estorno
    Dado que hoje é "2027-03-01"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    E que o reembolso do chamado "C1" foi aprovado
    Quando eu tento aprovar o reembolso do chamado "C1"
    Então a decisão é rejeitada porque o chamado "C1" já foi decidido
    E o pedido "P1" tem exatamente "1" estorno

  # RN007 - Recusa preserva o estado do pedido
  Cenário: Recusar um reembolso não altera o pedido nem os ingressos
    Dado que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que o pedido "P1" tem os ingressos "I1" e "I2"
    E que sou um atendente do evento "E1"
    Quando eu recuso o reembolso do chamado "C1" com a justificativa "Fora do prazo previsto em contrato"
    Então o reembolso é recusado com sucesso
    E o pedido "P1" continua na situação "pago"
    E o pedido "P1" não tem nenhum estorno
    E o ingresso "I1" continua válido

  Cenário: Não é possível recusar um reembolso já aprovado
    Dado que hoje é "2027-03-01"
    E que existe o chamado "C1" de tipo "reembolso" sobre o pedido "P1" do comprador "ana"
    E que sou um atendente do evento "E1"
    E que o reembolso do chamado "C1" foi aprovado
    Quando eu tento recusar o reembolso do chamado "C1" com a justificativa "Fora do prazo previsto em contrato"
    Então a decisão é rejeitada porque o chamado "C1" já foi decidido

  # RN008 - Reembolso de evento cancelado dispensa solicitação
  Cenário: Não é possível abrir um chamado de reembolso sobre pedido de evento cancelado
    Dado que o evento "E1" foi cancelado
    E que sou o comprador "ana"
    Quando eu tento abrir o chamado "C1" de tipo "reembolso" sobre o pedido "P1" com o texto "Quero meu dinheiro"
    Então a abertura é rejeitada porque o pedido "P1" está cancelado


  # Assunto e motivo
  Cenário: O assunto do chamado é registrado na abertura
    Dado que sou o comprador "ana"
    Quando eu abro o chamado "C1" de assunto "Dúvida sobre identificação do ingresso" e tipo "dúvida" sobre o pedido "P1" com o texto "Onde consulto o nome do ingresso?"
    Então o chamado de identificador "C1" tem assunto "Dúvida sobre identificação do ingresso"

  Cenário: Um chamado de reembolso registra o motivo escolhido
    Dado que sou o comprador "ana"
    Quando eu abro o chamado "C1" de assunto "Não poderei comparecer" e tipo "reembolso" com motivo "IMPOSSIBILIDADE_DE_COMPARECIMENTO" sobre o pedido "P1" com o texto "Tive um imprevisto"
    Então o chamado de identificador "C1" tem motivo "IMPOSSIBILIDADE_DE_COMPARECIMENTO"

  Cenário: Um chamado de dúvida não aceita motivo de reembolso
    Dado que sou o comprador "ana"
    Quando eu tento abrir o chamado "C1" de assunto "Dúvida" e tipo "dúvida" com motivo "DESISTENCIA" sobre o pedido "P1" com o texto "Pergunta"
    Então a operação é recusada com a mensagem "Somente chamados de reembolso possuem motivo"

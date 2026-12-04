# language: pt
Funcionalidade: Gerenciar o ingresso emitido
  Para usar, corrigir, transferir ou cancelar um ingresso comprado
  Como comprador, titular ou integrante da equipe de entrada
  Quero consultar o ingresso, alterar sua titularidade, cancelá-lo e validá-lo na portaria

  Contexto:
    Dado que existe o evento publicado "Festival de Verão"
    E que o evento começa às 20:00 e termina às 23:00
    E que o evento possui o lote vigente "Pista" com 100 unidades ao preço de 100,00
    E que sou o comprador "Lucas"
    E que comprei 2 ingressos do lote "Pista" e o pedido foi aprovado
    E que são 10:00

  # RN001 - Consulta restrita ao titular e ao comprador
  Cenário: O comprador consulta o ingresso e o código de validação
    Quando eu consulto o ingresso 1
    Então vejo o código de validação do ingresso 1

  Cenário: O titular consulta o ingresso e o código de validação
    Dado que sou o usuário "ana" com o e-mail "ana@exemplo.com"
    Quando eu consulto o ingresso 2
    Então vejo o código de validação do ingresso 2

  Cenário: Um terceiro não consulta o ingresso
    Dado que sou o usuário "carlos" com o e-mail "carlos@exemplo.com"
    Quando eu tento consultar o ingresso 1
    Então a ação é rejeitada por falta de autorização

  # RN002 - Ingresso válido enquanto emitido e não utilizado
  Cenário: Um ingresso cancelado não pode mais ser alterado
    Dado que o ingresso 1 foi cancelado
    Quando eu tento corrigir o titular do ingresso 1 para "Lucas Souza" com o e-mail "lucas@exemplo.com"
    Então a operação é rejeitada informando que o ingresso 1 não está válido

  Cenário: Um ingresso utilizado não pode ser cancelado
    Dado que o ingresso 1 foi utilizado na portaria às 19:00
    Quando eu tento cancelar o ingresso 1
    Então a operação é rejeitada informando que o ingresso 1 não está válido

  Cenário: Um ingresso invalidado pelo cancelamento do evento não pode ser transferido
    Dado que o ingresso 1 foi invalidado
    Quando eu tento transferir o ingresso 1 para "Bruna Lima" com o e-mail "bruna@exemplo.com"
    Então a operação é rejeitada informando que o ingresso 1 não está válido

  Cenário: Não é possível gerenciar ingressos de um pedido que não foi pago
    Dado que o pedido ainda está aguardando pagamento
    Quando eu tento cancelar o ingresso 1
    Então a operação é rejeitada informando que o pedido não está aprovado

  # RN003 - Correção do titular preserva o código de validação
  Cenário: Corrigir o titular mantém o código de validação
    Quando eu corrijo o titular do ingresso 1 para "Lucas Souza" com o e-mail "lucas.souza@exemplo.com"
    Então o titular do ingresso 1 é "Lucas Souza" com o e-mail "lucas.souza@exemplo.com"
    E o código de validação do ingresso 1 não mudou

  Cenário: A correção do titular é recusada depois do início do evento
    Dado que são 20:30
    Quando eu tento corrigir o titular do ingresso 1 para "Lucas Souza" com o e-mail "lucas.souza@exemplo.com"
    Então a operação é rejeitada informando que o evento já começou

  Cenário: Só o comprador corrige o titular
    Dado que sou o usuário "ana" com o e-mail "ana@exemplo.com"
    Quando eu tento corrigir o titular do ingresso 2 para "Ana Lima" com o e-mail "ana@exemplo.com"
    Então a ação é rejeitada por falta de autorização

  # RN004 - Transferência troca o titular e substitui o código
  Cenário: Transferir o ingresso troca o titular e o código de validação
    Quando eu transfiro o ingresso 1 para "Bruna Lima" com o e-mail "bruna@exemplo.com"
    Então o titular do ingresso 1 é "Bruna Lima" com o e-mail "bruna@exemplo.com"
    E o código de validação do ingresso 1 mudou
    E o pedido continua com 2 ingressos emitidos

  Cenário: O código anterior deixa de ser aceito depois da transferência
    Dado que sou integrante da equipe de entrada do evento
    E que o código do ingresso 1 foi substituído por uma transferência
    E que são 18:30
    Quando eu leio o código anterior do ingresso 1 na portaria
    Então a leitura é negada informando que o código foi substituído por uma transferência

  # RN005 - Transferência restrita a ingresso comum
  Cenário: Ingresso de cortesia não pode ser transferido
    Dado que o ingresso 1 é da categoria "Cortesia"
    Quando eu tento transferir o ingresso 1 para "Bruna Lima" com o e-mail "bruna@exemplo.com"
    Então a operação é rejeitada informando que o ingresso 1 não pode ser transferido

  Cenário: Ingresso de categoria especial não pode ser transferido
    Dado que o ingresso 1 é da categoria "Meia-entrada"
    Quando eu tento transferir o ingresso 1 para "Bruna Lima" com o e-mail "bruna@exemplo.com"
    Então a operação é rejeitada informando que o ingresso 1 não pode ser transferido

  Cenário: A transferência é recusada depois do início do evento
    Dado que são 20:30
    Quando eu tento transferir o ingresso 1 para "Bruna Lima" com o e-mail "bruna@exemplo.com"
    Então a operação é rejeitada informando que o evento já começou

  # RN006 - Cancelamento de ingresso é distinto de reembolso
  Cenário: Cancelar um ingresso devolve a unidade ao saldo livre do lote
    Dado que o lote "Pista" tem 98 unidades livres depois da compra
    Quando eu cancelo o ingresso 1
    Então o ingresso 1 fica cancelado
    E o lote "Pista" passa a ter 99 unidades livres
    E o valor do pedido continua 200,00

  Cenário: Cancelar um ingresso não altera os demais ingressos do pedido
    Quando eu cancelo o ingresso 1
    Então o ingresso 2 continua válido
    E o pedido continua aprovado

  Cenário: O cancelamento é recusado depois do início do evento
    Dado que são 20:30
    Quando eu tento cancelar o ingresso 1
    Então a operação é rejeitada informando que o evento já começou

  # RN007 - Cancelamento único por ingresso
  Cenário: Repetir o cancelamento não devolve a unidade novamente
    Dado que eu cancelei o ingresso 1
    Quando eu tento cancelar o ingresso 1
    Então a operação é rejeitada informando que o ingresso 1 não está válido
    E o lote "Pista" continua com 99 unidades livres

  # RN008 - Check-in apenas dentro do horário de entrada
  Cenário: Registrar o check-in com a portaria aberta
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    Quando eu leio o código do ingresso 1 na portaria
    Então o check-in do ingresso 1 é registrado às 18:30
    E o ingresso 1 fica utilizado

  Cenário: A leitura antes da abertura da portaria é recusada informando o horário
    Dado que sou integrante da equipe de entrada do evento
    E que são 17:00
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a leitura é negada informando que a portaria abre às 18:00

  Cenário: A leitura depois do encerramento da portaria é recusada
    Dado que sou integrante da equipe de entrada do evento
    E que são 23:30
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a leitura é negada informando que a portaria já foi encerrada

  # RN009 - Ingresso utilizado não entra duas vezes
  Cenário: A segunda leitura do mesmo código é negada com o registro anterior
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    E que o ingresso 1 foi lido na portaria
    E que são 18:45
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a leitura é negada informando que o ingresso já foi utilizado às 18:30

  Cenário: Código inexistente é negado
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    Quando eu tento ler o código "INEXISTENTE" na portaria
    Então a leitura é negada informando que o código de validação não existe

  Cenário: Código de ingresso cancelado é negado
    Dado que sou integrante da equipe de entrada do evento
    E que o ingresso 1 foi cancelado
    E que são 18:30
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a leitura é negada informando que o ingresso foi cancelado

  Cenário: Código de ingresso invalidado é negado
    Dado que sou integrante da equipe de entrada do evento
    E que o ingresso 1 foi invalidado
    E que são 18:30
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a leitura é negada informando que o ingresso foi invalidado

  # RN010 - Reversão de check-in restrita à equipe do evento
  Cenário: Quem não é da equipe do evento não registra check-in
    Dado que são 18:30
    Quando eu tento ler o código do ingresso 1 na portaria
    Então a ação é rejeitada por falta de autorização

  Cenário: Reverter um check-in devolve o ingresso ao estado válido
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    E que o ingresso 1 foi lido na portaria
    Quando eu reverto o check-in do ingresso 1 confirmando a reversão
    Então o ingresso 1 volta a ficar válido
    E o histórico do ingresso 1 preserva o check-in revertido das 18:30

  Cenário: A reversão exige confirmação
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    E que o ingresso 1 foi lido na portaria
    Quando eu tento reverter o check-in do ingresso 1 sem confirmar
    Então a operação é rejeitada informando que a reversão exige confirmação
    E o ingresso 1 fica utilizado

  Cenário: Quem não é da equipe do evento não reverte check-in
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    E que o ingresso 1 foi lido na portaria
    E que sou o usuário "carlos" com o e-mail "carlos@exemplo.com"
    Quando eu tento reverter o check-in do ingresso 1 confirmando a reversão
    Então a ação é rejeitada por falta de autorização

  Cenário: Um ingresso revertido pode ser lido novamente
    Dado que sou integrante da equipe de entrada do evento
    E que são 18:30
    E que o ingresso 1 foi lido na portaria
    E que o check-in do ingresso 1 foi revertido
    Quando eu leio o código do ingresso 1 na portaria
    Então o ingresso 1 fica utilizado
    E o histórico do ingresso 1 possui 2 registros de check-in

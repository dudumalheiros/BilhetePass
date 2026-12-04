# language: pt
Funcionalidade: Gerenciar eventos
  Para divulgar um evento e vender seus ingressos
  Como organizador do evento
  Quero incluir, buscar, alterar, publicar, reagendar, cancelar e excluir eventos,
  respeitando as regras de capacidade do local, de publicação e de cancelamento

  Contexto:
    Dado que hoje é "2027-01-10"
    E que não existe nenhum evento cadastrado
    E que existe um local de identificador "L1", nome "Classic Hall" e capacidade "500"

  Cenário: Incluir um evento
    Dado que sou um usuário administrador
    Quando eu incluo o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Então o evento é incluído com sucesso
    E o evento de identificador "E1" passa a existir
    E o evento de identificador "E1" está na situação "rascunho"

  Cenário: Não é possível incluir um evento sem autorização de administrador
    Dado que sou um usuário sem autorização de administrador
    Quando eu tento incluir o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Então a inclusão é rejeitada por falta de autorização

  Cenário: Não é possível incluir um evento com identificador já existente
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento incluir o evento de identificador "E1", nome "Samba na Praia" no local "L1" na data "2027-04-20"
    Então a inclusão é rejeitada porque já existe um evento com o identificador "E1"

  Cenário: Buscar um evento existente
    Dado que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que sou um usuário sem autorização de administrador
    Quando eu busco o evento de identificador "E1"
    Então o evento encontrado tem nome "Rock in Recife" e data "2027-03-15"

  Cenário: Não é possível buscar um evento inexistente
    Dado que sou um usuário sem autorização de administrador
    Quando eu tento buscar o evento de identificador "E1"
    Então a busca é rejeitada porque não existe evento com o identificador "E1"

  # RN001 - Publicação exige ao menos um lote válido
  Cenário: Publicar um evento que possui um lote válido
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    Quando eu publico o evento de identificador "E1"
    Então o evento é publicado com sucesso
    E o evento de identificador "E1" está na situação "publicado"

  Cenário: Não é possível publicar um evento sem nenhum lote
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento publicar o evento de identificador "E1"
    Então a publicação é rejeitada porque o evento não possui nenhum lote válido
    E o evento de identificador "E1" continua na situação "rascunho"

  Cenário: Não é possível publicar um evento cujo único lote encerra a vigência antes de hoje
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2026-11-01" a "2026-12-31"
    Quando eu tento publicar o evento de identificador "E1"
    Então a publicação é rejeitada porque o evento não possui nenhum lote válido

  Cenário: Não é possível publicar um evento sem autorização de administrador
    Dado que sou um usuário sem autorização de administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    Quando eu tento publicar o evento de identificador "E1"
    Então a publicação é rejeitada por falta de autorização

  # RN002 - Capacidade dos lotes limitada pela capacidade do local
  Cenário: Publicar um evento cuja soma dos lotes iguala a capacidade do local
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "300", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que o evento "E1" tem o lote "L1B" de quantidade "200", preço "120.00" e vigência de "2027-01-01" a "2027-03-14"
    Quando eu publico o evento de identificador "E1"
    Então o evento é publicado com sucesso

  Cenário: Não é possível publicar um evento cuja soma dos lotes excede a capacidade do local
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "300", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que o evento "E1" tem o lote "L1B" de quantidade "250", preço "120.00" e vigência de "2027-01-01" a "2027-03-14"
    Quando eu tento publicar o evento de identificador "E1"
    Então a publicação é rejeitada porque a soma dos lotes "550" excede a capacidade do local "500"

  # RN003 - Exclusão restrita a eventos nunca publicados
  Cenário: Excluir um evento nunca publicado
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu excluo o evento de identificador "E1"
    Então o evento é excluído com sucesso
    E o evento de identificador "E1" deixa de existir

  Cenário: Não é possível excluir um evento publicado
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento excluir o evento de identificador "E1"
    Então a exclusão é rejeitada porque o evento "E1" já foi publicado
    E o evento de identificador "E1" continua a existir

  Cenário: Não é possível excluir um evento cancelado
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" foi cancelado
    Quando eu tento excluir o evento de identificador "E1"
    Então a exclusão é rejeitada porque o evento "E1" já foi publicado

  # RN004 - Reagendamento preserva ingressos quando os períodos são compatíveis
  Cenário: Reagendar um evento preservando os ingressos emitidos
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que existe um ingresso emitido "I1" do lote "L1A"
    Quando eu reagendo o evento de identificador "E1" para a data "2027-03-20"
    Então o reagendamento é realizado com sucesso
    E o evento de identificador "E1" passa a ter data "2027-03-20"
    E o ingresso "I1" continua válido

  Cenário: Não é possível reagendar um evento para data anterior ao fim da vigência de um lote
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    Quando eu tento reagendar o evento de identificador "E1" para a data "2027-02-01"
    Então o reagendamento é rejeitado porque a nova data é incompatível com a vigência do lote "L1A"
    E o evento de identificador "E1" continua a ter data "2027-03-15"

  Cenário: Não é possível reagendar um evento sem autorização de administrador
    Dado que sou um usuário sem autorização de administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento reagendar o evento de identificador "E1" para a data "2027-03-20"
    Então o reagendamento é rejeitado por falta de autorização

  # RN005 - Cancelamento bloqueia vendas e reembolsa integralmente
  Cenário: Cancelar um evento bloqueia vendas, invalida ingressos e estorna os pedidos pagos
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que existe um pedido pago "P1" de valor "160.00" com os ingressos "I1" e "I2" do lote "L1A"
    Quando eu cancelo o evento de identificador "E1"
    Então o cancelamento é realizado com sucesso
    E o evento de identificador "E1" está na situação "cancelado"
    E o lote "L1A" não aceita novas reservas
    E o ingresso "I1" está inválido
    E o pedido "P1" tem um estorno de "160.00"

  Cenário: Cancelar um evento às vésperas estorna integralmente
    Dado que sou um usuário administrador
    E que hoje é "2027-03-14"
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que existe um pedido pago "P1" de valor "160.00" com os ingressos "I1" e "I2" do lote "L1A"
    Quando eu cancelo o evento de identificador "E1"
    Então o pedido "P1" tem um estorno de "160.00"

  Cenário: Cancelar um evento cancela as reservas pendentes
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que existe uma reserva pendente "R1" de quantidade "2" no lote "L1A"
    Quando eu cancelo o evento de identificador "E1"
    Então a reserva "R1" está cancelada

  Cenário: Não é possível cancelar um evento que não foi publicado
    Dado que sou um usuário administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento cancelar o evento de identificador "E1"
    Então o cancelamento é rejeitado porque o evento "E1" não está publicado

  # RN006 - Estorno do cancelamento é único por pedido
  Cenário: Cancelar um evento já cancelado não gera novo estorno
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01" a "2027-03-14"
    E que existe um pedido pago "P1" de valor "160.00" com os ingressos "I1" e "I2" do lote "L1A"
    E que o evento "E1" foi cancelado
    Quando eu tento cancelar o evento de identificador "E1"
    Então o cancelamento é rejeitado porque o evento "E1" já está cancelado
    E o pedido "P1" tem exatamente "1" estorno

  # RN007 - Alteração de dados não altera a data anunciada
  Cenário: Alterar os dados de um evento publicado não altera a data anunciada
    Dado que sou um usuário administrador
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu altero o evento de identificador "E1" para nome "Rock in Recife 2027"
    Então o evento é alterado com sucesso
    E o evento de identificador "E1" passa a ter nome "Rock in Recife 2027"
    E o evento de identificador "E1" continua a ter data "2027-03-15"

  Cenário: Não é possível alterar um evento sem autorização de administrador
    Dado que sou um usuário sem autorização de administrador
    E que existe o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    Quando eu tento alterar o evento de identificador "E1" para nome "Rock in Recife 2027"
    Então a alteração é rejeitada por falta de autorização

  Cenário: Não é possível alterar um evento inexistente
    Dado que sou um usuário administrador
    Quando eu tento alterar o evento de identificador "E1" para nome "Rock in Recife 2027"
    Então a alteração é rejeitada porque não existe evento com o identificador "E1"

  # RN008 - Término do evento não antecede o início
  Cenário: Não é possível cadastrar um evento cujo término antecede o início
    Dado que sou um usuário administrador
    E que existe um local de identificador "L1", nome "Classic Hall" e capacidade "500"
    Quando eu tento incluir o evento de identificador "E1", nome "Rock in Recife" no local "L1" com início "2027-03-15 20:00" e término "2027-03-15 18:00"
    Então a operação é recusada com a mensagem "O término do evento não pode ser anterior ao início"

  Cenário: Cadastrar um evento com categoria e classificação etária
    Dado que sou um usuário administrador
    E que existe um local de identificador "L1", nome "Classic Hall" e capacidade "500"
    Quando eu incluo o evento de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15" com categoria "FESTIVAL" e classificação etária "DEZOITO_ANOS"
    Então o evento é incluído com sucesso
    E o evento de identificador "E1" tem categoria "FESTIVAL" e classificação etária "DEZOITO_ANOS"

  # RN004 - Reagendamento compara com o término das vendas
  Cenário: Reagendar para um horário anterior ao término das vendas do lote é recusado
    Dado que sou um usuário administrador
    E que existe um local de identificador "L1", nome "Classic Hall" e capacidade "500"
    E que existe o evento publicado de identificador "E1", nome "Rock in Recife" no local "L1" na data "2027-03-15"
    E que o evento "E1" tem o lote "L1A" de quantidade "100", preço "80.00" e vigência de "2027-01-01 00:00" a "2027-03-14 12:00"
    Quando eu tento reagendar o evento de identificador "E1" para a data "2027-03-14 10:00"
    Então a operação é recusada com a mensagem "A nova data é incompatível com a vigência do lote L1A"

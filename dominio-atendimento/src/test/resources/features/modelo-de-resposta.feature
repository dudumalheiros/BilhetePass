# language: pt
Funcionalidade: Manter modelos de resposta do atendimento
  Para responder os chamados com agilidade
  Como integrante da equipe de atendimento
  Quero manter um cadastro de respostas prontas

  Contexto:
    Dado que não existe nenhum modelo de resposta cadastrado

  @RN001
  Cenário: A equipe inclui um modelo de resposta
    Dado que estou autenticado como integrante da equipe de atendimento
    Quando eu incluo o modelo "Prazo de reembolso" do tipo "REEMBOLSO" com o texto "O estorno ocorre em até 7 dias úteis."
    Então o modelo "Prazo de reembolso" passa a existir ativo

  @RN001
  Cenário: Um comprador não inclui modelos de resposta
    Dado que estou autenticado como comprador sem acesso aos modelos de resposta
    Quando eu incluo o modelo "Prazo de reembolso" do tipo "REEMBOLSO" com o texto "O estorno ocorre em até 7 dias úteis."
    Então o cadastro do modelo é recusado por falta de autorização

  @RN001
  Cenário: Um comprador não consulta modelos de resposta
    Dado que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    E que estou autenticado como comprador sem acesso aos modelos de resposta
    Quando eu consulto o modelo "Horário dos portões"
    Então o cadastro do modelo é recusado por falta de autorização

  @RN002
  Cenário: Não é possível incluir dois modelos com o mesmo título
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu incluo o modelo "HORÁRIO DOS PORTÕES" do tipo "DUVIDA" com o texto "Outro texto."
    Então o modelo é recusado com a mensagem "Já existe um modelo de resposta com o título HORÁRIO DOS PORTÕES"

  @RN002
  Cenário: Não é possível renomear um modelo para o título de outro
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    E que existe o modelo "Prazo de reembolso" do tipo "REEMBOLSO" com o texto "O estorno ocorre em até 7 dias úteis."
    Quando eu altero o título do modelo "Prazo de reembolso" para "Horário dos portões"
    Então o modelo é recusado com a mensagem "Já existe um modelo de resposta com o título Horário dos portões"

  @RN002
  Cenário: Alterar o texto mantendo o próprio título
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu altero o texto do modelo "Horário dos portões" para "Os portões abrem 3 horas antes."
    Então o modelo "Horário dos portões" passa a ter o texto "Os portões abrem 3 horas antes."

  @RN003
  Cenário: O título do modelo é obrigatório
    Dado que estou autenticado como integrante da equipe de atendimento
    Quando eu incluo o modelo "   " do tipo "DUVIDA" com o texto "Texto qualquer."
    Então o modelo é recusado com a mensagem "O título do modelo de resposta é obrigatório"

  @RN003
  Cenário: O título do modelo tem no máximo 80 caracteres
    Dado que estou autenticado como integrante da equipe de atendimento
    Quando eu incluo um modelo do tipo "DUVIDA" com título de 81 caracteres
    Então o modelo é recusado com a mensagem "O título do modelo de resposta tem no máximo 80 caracteres"

  @RN003
  Cenário: O texto do modelo tem no máximo 1000 caracteres
    Dado que estou autenticado como integrante da equipe de atendimento
    Quando eu incluo um modelo do tipo "DUVIDA" com texto de 1001 caracteres
    Então o modelo é recusado com a mensagem "O texto do modelo de resposta tem no máximo 1000 caracteres"

  @RN004
  Cenário: Não é possível incluir um modelo inativo
    Dado que estou autenticado como integrante da equipe de atendimento
    Quando eu incluo o modelo inativo "Prazo de reembolso" do tipo "REEMBOLSO" com o texto "O estorno ocorre em até 7 dias úteis."
    Então o modelo é recusado com a mensagem "Um modelo de resposta é sempre incluído ativo"

  @RN005
  Cenário: Desativar um modelo ativo
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu desativo o modelo "Horário dos portões"
    Então o modelo "Horário dos portões" fica inativo

  @RN005
  Cenário: Não é possível alterar o texto de um modelo inativo
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo inativo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu altero o texto do modelo "Horário dos portões" para "Os portões abrem 3 horas antes."
    Então o modelo é recusado com a mensagem "Um modelo de resposta inativo só pode ser reativado"

  @RN005
  Cenário: Reativar um modelo inativo
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo inativo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu reativo o modelo "Horário dos portões"
    Então o modelo "Horário dos portões" passa a existir ativo

  @RN005
  Cenário: Não é possível reativar alterando o texto ao mesmo tempo
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo inativo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu reativo o modelo "Horário dos portões" com o texto "Os portões abrem 3 horas antes."
    Então o modelo é recusado com a mensagem "Um modelo de resposta inativo só pode ser reativado"

  Cenário: A equipe exclui um modelo de resposta
    Dado que estou autenticado como integrante da equipe de atendimento
    E que existe o modelo "Horário dos portões" do tipo "DUVIDA" com o texto "Os portões abrem 2 horas antes."
    Quando eu excluo o modelo "Horário dos portões"
    Então o modelo "Horário dos portões" deixa de existir

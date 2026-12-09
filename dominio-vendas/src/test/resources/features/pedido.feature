# language: pt
Funcionalidade: Comprar ingressos
  Para adquirir ingressos de um evento
  Como comprador
  Quero reservar ingressos, identificar os titulares, pagar o pedido
  e receber os ingressos emitidos, respeitando o estoque dos lotes e o prazo da reserva

  Contexto:
    Dado que existe o evento publicado "Festival de Verão"
    E que o evento possui o lote vigente "Pista" com 100 unidades ao preço de 100,00
    E que o evento possui o lote vigente "VIP" com 50 unidades ao preço de 200,00
    E que sou o comprador "Lucas"

  # RN001 - Venda restrita a evento publicado
  Cenário: Reservar ingressos de um evento publicado
    Quando eu reservo 2 ingressos do lote "Pista"
    Então a reserva é criada com sucesso
    E o pedido fica aguardando pagamento

  Cenário: Não é possível reservar ingressos de um evento em rascunho
    Dado que o evento está em rascunho
    Quando eu tento reservar 2 ingressos do lote "Pista"
    Então a reserva é rejeitada porque o evento não está publicado

  Cenário: Não é possível reservar ingressos de um evento cancelado
    Dado que o evento está cancelado
    Quando eu tento reservar 2 ingressos do lote "Pista"
    Então a reserva é rejeitada porque o evento está cancelado

  # RN002 - Seleção limitada ao saldo livre do lote vigente
  Cenário: Reservar exatamente o saldo livre do lote
    Dado que o lote "Pista" possui 98 unidades vendidas ou reservadas
    Quando eu reservo 2 ingressos do lote "Pista"
    Então a reserva é criada com sucesso
    E o lote "Pista" passa a ter 0 unidades livres

  Cenário: Não é possível reservar mais ingressos do que o saldo livre
    Dado que o lote "Pista" possui 98 unidades vendidas ou reservadas
    Quando eu tento reservar 3 ingressos do lote "Pista"
    Então a reserva é rejeitada porque o lote "Pista" possui apenas 2 unidades livres

  Cenário: Não é possível reservar ingressos de um lote esgotado
    Dado que o lote "Pista" possui 100 unidades vendidas ou reservadas
    Quando eu tento reservar 1 ingresso do lote "Pista"
    Então a reserva é rejeitada porque o lote "Pista" está esgotado

  Cenário: Não é possível reservar ingressos de um lote fora da vigência
    Dado que o lote "Pista" não está vigente
    Quando eu tento reservar 1 ingresso do lote "Pista"
    Então a reserva é rejeitada porque o lote "Pista" não está vigente

  Cenário: Não é possível reservar uma quantidade menor que um
    Quando eu tento reservar 0 ingressos do lote "Pista"
    Então a reserva é rejeitada porque a quantidade deve ser maior que zero

  # RN003 - Preço do lote vigente na data da reserva
  Cenário: A reserva usa o preço do lote vigente
    Quando eu reservo 2 ingressos do lote "Pista"
    Então o subtotal do pedido é 200,00

  Cenário: O preço da reserva não muda quando o preço do lote muda depois
    Dado que reservei 2 ingressos do lote "Pista"
    Quando o preço do lote "Pista" passa a ser 150,00
    Então o subtotal do pedido continua sendo 200,00

  # RN004 - Reserva com prazo de quinze minutos
  Cenário: A reserva vence quinze minutos após sua criação
    Dado que são 14:00
    Quando eu reservo 2 ingressos do lote "Pista"
    Então a reserva vence às 14:15

  Cenário: Retomar a compra enquanto a reserva está vigente
    Dado que são 14:00
    E que reservei 2 ingressos do lote "Pista"
    Quando são 14:14
    Então a reserva continua vigente

  Cenário: A reserva está vencida no instante do vencimento
    Dado que são 14:00
    E que reservei 2 ingressos do lote "Pista"
    Quando são 14:15
    Então a reserva está vencida

  # RN005 - Expiração devolve o saldo uma única vez
  Cenário: Expirar uma reserva devolve as unidades ao lote
    Dado que são 14:00
    E que reservei 2 ingressos do lote "Pista"
    E que são 14:15
    Quando a reserva é expirada
    Então o pedido fica expirado
    E o lote "Pista" passa a ter 100 unidades livres

  Cenário: Expirar uma reserva duas vezes não devolve as unidades duas vezes
    Dado que são 14:00
    E que reservei 2 ingressos do lote "Pista"
    E que são 14:15
    E que a reserva foi expirada
    Quando a reserva é expirada novamente
    Então o lote "Pista" continua com 100 unidades livres

  Cenário: Não é possível expirar uma reserva ainda vigente
    Dado que são 14:00
    E que reservei 2 ingressos do lote "Pista"
    Quando tento expirar a reserva às 14:10
    Então a expiração é rejeitada porque a reserva ainda está vigente

  Cenário: Não é possível expirar um pedido já pago
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que o pedido foi pago com cartão e aprovado
    Quando tento expirar a reserva
    Então a expiração é rejeitada porque o pedido já foi pago

  # RN006 - Titular identificado para cada ingresso
  Cenário: Informar o titular de cada ingresso
    Dado que reservei 2 ingressos do lote "Pista"
    Quando informo o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E informo o titular "Marina Souza" com e-mail "marina@exemplo.com" para o ingresso 2
    Então todos os ingressos do pedido têm titular

  Cenário: Não é possível informar um titular sem nome
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento informar o titular "" com e-mail "lucas@exemplo.com" para o ingresso 1
    Então a identificação é rejeitada porque o nome do titular está em branco

  Cenário: Não é possível informar um titular com e-mail inválido
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento informar o titular "Lucas Silva" com e-mail "lucas" para o ingresso 1
    Então a identificação é rejeitada porque o e-mail do titular é inválido

  Cenário: Não é possível informar o titular de um ingresso inexistente
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento informar o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 2
    Então a identificação é rejeitada porque o pedido não possui o ingresso 2

  Cenário: Não é possível pagar um pedido com ingresso sem titular
    Dado que reservei 2 ingressos do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    Quando tento pagar o pedido com cartão
    Então o pagamento é rejeitado porque o ingresso 2 não possui titular

  # RN007 - Meia-entrada e categoria especial exigem autorização
  Cenário: Reservar meia-entrada com autorização
    Dado que possuo autorização para a categoria "Meia-entrada"
    Quando eu reservo 1 ingresso de meia-entrada do lote "Pista"
    Então a reserva é criada com sucesso
    E o subtotal do pedido é 50,00

  Cenário: A autorização de meia-entrada vale para um único ingresso
    Dado que possuo autorização para a categoria "Meia-entrada"
    Quando eu tento reservar 2 ingresso de meia-entrada do lote "Pista"
    Então a reserva é rejeitada porque a autorização para a categoria "Meia-entrada" vale para um único ingresso

  Cenário: A autorização de meia-entrada não pode ser usada em duas reservas
    Dado que possuo autorização para a categoria "Meia-entrada"
    E que reservei 1 ingresso de meia-entrada do lote "Pista"
    Quando eu tento reservar 1 ingresso de meia-entrada do lote "Pista"
    Então a reserva é rejeitada porque a autorização para a categoria "Meia-entrada" já foi usada

  Cenário: Não é possível reservar meia-entrada sem autorização
    Quando eu tento reservar 1 ingresso de meia-entrada do lote "Pista"
    Então a reserva é rejeitada porque o comprador não possui autorização para a categoria "Meia-entrada"

  Cenário: A autorização, sozinha, não separa unidade alguma
    Dado que possuo autorização para a categoria "Meia-entrada"
    Então o lote "Pista" continua com 100 unidades livres

  Cenário: Pagar exige reserva mesmo com autorização de categoria
    Dado que possuo autorização para a categoria "Meia-entrada"
    Quando tento pagar sem ter feito uma reserva
    Então o pagamento é rejeitado porque não existe reserva vigente

  # RN008 - Desconto do cupom incide sobre o subtotal do pedido
  Cenário: Aplicar um cupom percentual ao pedido
    Dado que existe o cupom "AMIGO10" de 10% ativo e dentro da validade
    E que possuo autorização para a categoria "Meia-entrada"
    E que reservei 1 ingresso de meia-entrada do lote "Pista" e 1 ingresso inteiro do lote "VIP"
    Quando aplico o cupom "AMIGO10"
    Então o subtotal do pedido é 250,00
    E o desconto do pedido é 25,00
    E o total a pagar é 225,00

  Cenário: Aplicar um cupom de valor fixo ao pedido
    Dado que existe o cupom "DEZREAIS" de 10,00 ativo e dentro da validade
    E que reservei 2 ingressos do lote "Pista"
    Quando aplico o cupom "DEZREAIS"
    Então o desconto do pedido é 10,00
    E o total a pagar é 190,00

  Cenário: O desconto não torna o total negativo
    Dado que existe o cupom "GRANDE" de 500,00 ativo e dentro da validade
    E que reservei 1 ingresso do lote "Pista"
    Quando aplico o cupom "GRANDE"
    Então o total a pagar é 0,00

  Cenário: Não é possível aplicar um cupom inexistente
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento aplicar o cupom "NAOEXISTE"
    Então a aplicação é rejeitada porque não existe o cupom "NAOEXISTE"

  Cenário: Não é possível aplicar um cupom desativado
    Dado que existe o cupom "ANTIGO" de 10% desativado
    E que reservei 1 ingresso do lote "Pista"
    Quando tento aplicar o cupom "ANTIGO"
    Então a aplicação é rejeitada porque o cupom "ANTIGO" não está ativo

  Cenário: Não é possível aplicar um cupom vencido
    Dado que existe o cupom "VENCIDO" de 10% com validade encerrada
    E que reservei 1 ingresso do lote "Pista"
    Quando tento aplicar o cupom "VENCIDO"
    Então a aplicação é rejeitada porque o cupom "VENCIDO" está fora da validade

  Cenário: Não é possível aplicar um cupom sem usos disponíveis
    Dado que existe o cupom "ESGOTADO" de 10% sem usos disponíveis
    E que reservei 1 ingresso do lote "Pista"
    Quando tento aplicar o cupom "ESGOTADO"
    Então a aplicação é rejeitada porque o cupom "ESGOTADO" não possui usos disponíveis

  Cenário: Não é possível aplicar um segundo cupom ao pedido
    Dado que existe o cupom "AMIGO10" de 10% ativo e dentro da validade
    E que existe o cupom "DEZREAIS" de 10,00 ativo e dentro da validade
    E que reservei 1 ingresso do lote "Pista"
    E que apliquei o cupom "AMIGO10"
    Quando tento aplicar o cupom "DEZREAIS"
    Então a aplicação é rejeitada porque o pedido já possui um cupom

  # RN009 - Pagamento exige reserva vigente
  Cenário: Pagar com a reserva vigente
    Dado que são 14:00
    E que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    Quando são 14:10
    E pago o pedido com cartão
    Então o pedido fica aguardando aprovação

  Cenário: Não é possível pagar com a reserva vencida
    Dado que são 14:00
    E que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    Quando são 14:15
    E tento pagar o pedido com cartão
    Então o pagamento é rejeitado porque a reserva está vencida

  # RN010 - Cartão recusado permite nova tentativa
  Cenário: Cartão recusado mantém titulares e resumo da compra
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que paguei o pedido com cartão
    Quando o cartão é recusado
    Então o pedido volta a aguardar pagamento
    E o titular do ingresso 1 continua sendo "Lucas Silva"
    E o subtotal do pedido continua sendo 100,00

  Cenário: Nova tentativa de pagamento após a recusa
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que o cartão foi recusado no primeiro pagamento
    Quando pago o pedido com cartão novamente
    Então o pedido fica aguardando aprovação

  Cenário: Não é possível tentar novamente após a reserva vencer
    Dado que são 14:00
    E que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que o cartão foi recusado no primeiro pagamento
    Quando são 14:16
    E tento pagar o pedido com cartão novamente
    Então o pagamento é rejeitado porque a reserva está vencida

  # RN011 - PIX só é aprovado após a confirmação do pagamento
  Cenário: Gerar a cobrança PIX não aprova o pedido
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    Quando gero a cobrança PIX
    Então o pedido fica aguardando pagamento
    E nenhum ingresso é emitido

  Cenário: Confirmar o pagamento PIX aprova o pedido
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que gerei a cobrança PIX
    Quando o pagamento PIX é confirmado
    Então o pedido fica aprovado

  Cenário: Não é possível confirmar um PIX sem cobrança gerada
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento confirmar o pagamento PIX
    Então a confirmação é rejeitada porque não existe cobrança PIX gerada

  Cenário: A cobrança PIX sem confirmação não impede a expiração da reserva
    Dado que são 14:00
    E que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que gerei a cobrança PIX
    E que são 14:15
    Quando a reserva é expirada
    Então o pedido fica expirado

  # RN012 - Emissão única de um ingresso por titular após a aprovação
  Cenário: Emitir um ingresso para cada titular após a aprovação
    Dado que reservei 2 ingressos do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que informei o titular "Marina Souza" com e-mail "marina@exemplo.com" para o ingresso 2
    Quando o pedido é pago com cartão e aprovado
    Então são emitidos 2 ingressos
    E o ingresso emitido para "Lucas Silva" possui código de validação
    E o ingresso emitido para "Marina Souza" possui código de validação
    E os códigos de validação dos ingressos são diferentes
    E as 2 unidades do lote "Pista" passam de reservadas para vendidas

  Cenário: A aprovação notificada duas vezes emite os ingressos uma única vez
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que o pedido foi pago com cartão e aprovado
    Quando a aprovação do pagamento é notificada novamente
    Então continuam emitidos apenas 1 ingresso
    E o lote "Pista" continua com 1 unidade vendida

  Cenário: Não é possível aprovar um pedido que não foi pago
    Dado que reservei 1 ingresso do lote "Pista"
    Quando tento aprovar o pagamento do pedido
    Então a aprovação é rejeitada porque o pedido não está aguardando aprovação

  # RN016 - Pedido acessível apenas ao comprador
  Cenário: O comprador consulta o próprio pedido
    Dado que reservei 1 ingresso do lote "Pista"
    Quando eu busco o pedido
    Então o pedido encontrado possui 1 ingresso

  Cenário: Não é possível consultar o pedido de outro comprador
    Dado que reservei 1 ingresso do lote "Pista"
    E que sou o comprador "Marina"
    Quando eu tento buscar o pedido
    Então a ação é rejeitada por falta de autorização

  Cenário: Não é possível informar o titular no pedido de outro comprador
    Dado que reservei 1 ingresso do lote "Pista"
    E que sou o comprador "Marina"
    Quando tento informar o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    Então a ação é rejeitada por falta de autorização

  Cenário: Um comprador não registra a aprovação do pagamento
    Dado que reservei 1 ingresso do lote "Pista"
    E que informei o titular "Lucas Silva" com e-mail "lucas@exemplo.com" para o ingresso 1
    E que paguei o pedido com cartão
    Quando tento aprovar o pagamento do pedido como comprador
    Então a ação é rejeitada por falta de autorização

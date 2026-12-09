# language: pt
Funcionalidade: Aguardar vaga na fila de espera
  Para ter chance de comprar ingresso de um lote esgotado
  Como comprador
  Quero entrar na fila de espera e receber uma oferta temporária quando surgir uma vaga

  Contexto:
    Dado que existe o evento publicado "Festival de Verão"
    E que o evento possui o lote vigente "Pista" com 2 unidades ao preço de 100,00
    E que o lote "Pista" está esgotado
    E que sou o comprador "Lucas"

  # RN013 - Fila de espera apenas para lote esgotado
  Cenário: Entrar na fila de um lote esgotado
    Quando eu entro na fila de espera do lote "Pista"
    Então eu passo a ocupar a posição 1 da fila
    E nenhuma unidade é reservada para mim

  Cenário: A fila respeita a ordem de entrada
    Dado que o comprador "Marina" está na fila de espera do lote "Pista"
    Quando eu entro na fila de espera do lote "Pista"
    Então eu passo a ocupar a posição 2 da fila

  Cenário: Não é possível entrar na fila de um lote com saldo livre
    Dado que o lote "Pista" possui 1 unidade livre
    Quando eu tento entrar na fila de espera do lote "Pista"
    Então a entrada na fila é rejeitada porque o lote "Pista" possui unidades livres

  Cenário: Não é possível entrar na fila de um lote fora da vigência
    Dado que o lote "Pista" não está vigente
    Quando eu tento entrar na fila de espera do lote "Pista"
    Então a entrada na fila é rejeitada porque o lote "Pista" não está vigente

  Cenário: Não é possível ocupar duas posições na fila do mesmo lote
    Dado que estou na fila de espera do lote "Pista"
    Quando eu tento entrar na fila de espera do lote "Pista"
    Então a entrada na fila é rejeitada porque o comprador já está na fila do lote "Pista"

  # RN014 - Vaga oferecida ao próximo da fila por tempo limitado
  Cenário: Uma vaga é oferecida ao primeiro da fila por quinze minutos
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que o comprador "Marina" está na fila de espera do lote "Pista" depois de mim
    Quando 1 unidade do lote "Pista" volta ao saldo livre
    Então eu recebo uma oferta de 1 unidade do lote "Pista" válida até as 14:15
    E o comprador "Marina" não recebe oferta

  Cenário: A unidade ofertada fica separada do saldo livre geral
    Dado que estou na fila de espera do lote "Pista"
    Quando 1 unidade do lote "Pista" volta ao saldo livre
    Então o lote "Pista" possui 0 unidades livres
    E 1 unidade do lote "Pista" está separada para a oferta

  Cenário: Aceitar a oferta cria uma reserva
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando são 14:10
    E eu aceito a oferta
    Então é criada uma reserva de 1 ingresso do lote "Pista" para mim
    E eu deixo a fila de espera

  Cenário: Não é possível aceitar uma oferta vencida
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando são 14:15
    E eu tento aceitar a oferta
    Então a aceitação é rejeitada porque a oferta está vencida

  Cenário: Unidades que voltam ao saldo livre de um lote sem fila não geram oferta
    Dado que ninguém está na fila de espera do lote "Pista"
    Quando 1 unidade do lote "Pista" volta ao saldo livre
    Então o lote "Pista" possui 1 unidade livre

  # RN015 - Oferta vencida ou recusada passa a vaga adiante
  Cenário: Oferta vencida passa a vaga ao próximo da fila
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que o comprador "Marina" está na fila de espera do lote "Pista" depois de mim
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando são 14:15
    E a oferta é expirada
    Então o comprador "Marina" recebe uma oferta de 1 unidade do lote "Pista" válida até as 14:30
    E eu deixo a fila de espera

  Cenário: Oferta recusada passa a vaga ao próximo da fila
    Dado que estou na fila de espera do lote "Pista"
    E que o comprador "Marina" está na fila de espera do lote "Pista" depois de mim
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando eu recuso a oferta
    Então o comprador "Marina" recebe uma oferta de 1 unidade do lote "Pista"
    E eu deixo a fila de espera

  Cenário: Oferta vencida sem mais ninguém na fila devolve a unidade ao saldo livre
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando são 14:15
    E a oferta é expirada
    Então o lote "Pista" possui 1 unidade livre

  Cenário: Expirar a oferta duas vezes devolve a unidade uma única vez
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que recebi uma oferta de 1 unidade do lote "Pista"
    E que são 14:15
    E que a oferta foi expirada
    Quando a oferta é expirada novamente
    Então o lote "Pista" continua com 1 unidade livre

  Cenário: Não é possível expirar uma oferta ainda vigente
    Dado que são 14:00
    E que estou na fila de espera do lote "Pista"
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando tento expirar a oferta às 14:10
    Então a expiração é rejeitada porque a oferta ainda está vigente

  # RN017 - O comprador pode sair da fila
  Cenário: Sair da fila de espera
    Dado que estou na fila de espera do lote "Pista"
    Quando eu saio da fila de espera
    Então eu deixo a fila de espera

  Cenário: Sair da fila adianta a posição de quem veio depois
    Dado que estou na fila de espera do lote "Pista"
    E que o comprador "Marina" está na fila de espera do lote "Pista" depois de mim
    Quando eu saio da fila de espera
    Então o comprador "Marina" passa a ocupar a posição 1 da fila

  Cenário: Quem saiu da fila pode entrar novamente
    Dado que estou na fila de espera do lote "Pista"
    E que saí da fila de espera
    Quando eu entro na fila de espera do lote "Pista"
    Então eu passo a ocupar a posição 1 da fila

  Cenário: Sair da fila com uma oferta passa a vaga ao próximo da fila
    Dado que estou na fila de espera do lote "Pista"
    E que o comprador "Marina" está na fila de espera do lote "Pista" depois de mim
    E que recebi uma oferta de 1 unidade do lote "Pista"
    Quando eu saio da fila de espera
    Então o comprador "Marina" recebe uma oferta de 1 unidade do lote "Pista"
    E eu deixo a fila de espera

  Cenário: Não é possível sair de uma entrada já encerrada
    Dado que estou na fila de espera do lote "Pista"
    E que saí da fila de espera
    Quando eu tento sair da fila de espera
    Então a saída é rejeitada porque a entrada não está ativa

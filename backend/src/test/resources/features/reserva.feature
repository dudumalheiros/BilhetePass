# language: pt
Funcionalidade: Reservar ingressos
  Para garantir meu lugar no evento
  Como comprador
  Quero bloquear unidades de um lote antes de pagar

  Contexto:
    Dado que hoje é "10/11/2026"

  Cenário: Reserva dentro da disponibilidade é aceita
    Dado que o lote "Lote 2" custa "180,00" e tem 400 unidades, vigente de "01/11/2026" a "30/11/2026"
    Quando "Ana" reserva 2 unidades do lote "Lote 2"
    Então a reserva é aceita
    E o lote "Lote 2" fica com 398 unidades disponíveis

  Cenário: Dois compradores disputam a última unidade
    Dado que o lote "Lote 2" custa "180,00" e tem 1 unidades, vigente de "01/11/2026" a "30/11/2026"
    E que "Ana" reserva 1 unidades do lote "Lote 2"
    Quando "Bruno" reserva 1 unidades do lote "Lote 2"
    Então a reserva é recusada
    E o lote "Lote 2" fica com 0 unidades disponíveis

  Cenário: Reserva expirada libera a unidade uma única vez
    Dado que o lote "Lote 2" custa "180,00" e tem 1 unidades, vigente de "01/11/2026" a "30/11/2026"
    E que "Ana" reserva 1 unidades do lote "Lote 2"
    Quando se passam 16 minutos
    E o sistema libera as reservas expiradas
    Então o lote "Lote 2" fica com 1 unidades disponíveis
    Quando o sistema libera as reservas expiradas
    Então o lote "Lote 2" fica com 1 unidades disponíveis

  Cenário: Venda fora do período do lote é recusada
    Dado que o lote "Lote 3" custa "220,00" e tem 300 unidades, vigente de "20/11/2026" a "30/11/2026"
    Quando "Ana" reserva 1 unidades do lote "Lote 3"
    Então a reserva é recusada

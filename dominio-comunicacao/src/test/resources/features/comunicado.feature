# language: pt
Funcionalidade: Comunicar compradores e seguidores do organizador

  Contexto:
    Dado que Lia integra a equipe do evento Jazz
    E que Ana e Bruno compraram ingressos do lote Pista do Jazz

  @RN001
  Cenário: Enviar comunicado para os compradores de um lote
    Quando Lia envia o comunicado "Portões abrem às 18h" ao lote Pista
    Então Ana e Bruno recebem o comunicado
    E o comunicado registra Lia como autora

  @RN001
  Cenário: Recusar envio por quem não integra a equipe do evento
    Quando Rui, que não integra a equipe, tenta enviar um comunicado ao lote Pista
    Então o envio é recusado por falta de autorização

  @RN001
  Cenário: Recusar comunicado para lote sem compradores
    Quando Lia tenta enviar um comunicado ao lote Camarote
    Então o envio é recusado porque o lote não possui compradores

  @RN002
  Cenário: Enviar comunicado aos seguidores do organizador
    Dado que Ana e Bruno seguem Lia
    Quando Lia envia o comunicado "Novo show anunciado" aos seus seguidores
    Então Ana e Bruno recebem o comunicado

  @RN002
  Cenário: Recusar comunicado para organizador sem seguidores
    Quando Lia tenta enviar um comunicado aos seus seguidores
    Então o envio é recusado porque não há seguidores

  @RN003
  Cenário: Votar em enquete enviada ao lote
    Dado que Lia enviou ao lote Pista uma enquete com as opções "Rock" e "Jazz"
    Quando Ana vota na opção "Jazz"
    Então a apuração mostra 1 voto para "Jazz" e nenhum para "Rock"

  @RN003
  Cenário: Recusar segundo voto do mesmo destinatário
    Dado que Lia enviou ao lote Pista uma enquete com as opções "Rock" e "Jazz"
    E que Ana votou na opção "Rock"
    Quando Ana tenta votar novamente
    Então o voto é recusado e a apuração continua com 1 voto

  @RN003
  Cenário: Recusar voto de quem não recebeu a enquete
    Dado que Lia enviou ao lote Pista uma enquete com as opções "Rock" e "Jazz"
    Quando Rui, que não recebeu a enquete, tenta votar
    Então o voto é recusado e a apuração continua sem votos

  @RN003
  Cenário: Recusar enquete com uma única opção
    Quando Lia tenta enviar ao lote Pista uma enquete com a única opção "Rock"
    Então o envio é recusado porque a enquete exige de 2 a 5 opções

  @RN004
  Cenário: Seguir um organizador
    Quando Rui segue o organizador Lia
    Então Rui passa a constar entre os seguidores de Lia

  @RN004
  Cenário: Recusar seguir o mesmo organizador duas vezes
    Dado que Rui segue o organizador Lia
    Quando Rui tenta seguir o organizador Lia novamente
    Então o pedido é recusado porque Rui já segue Lia

  @RN004
  Cenário: Deixar de seguir um organizador
    Dado que Rui segue o organizador Lia
    Quando Rui deixa de seguir o organizador Lia
    Então Rui não consta mais entre os seguidores de Lia

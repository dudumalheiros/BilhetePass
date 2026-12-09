# language: pt
Funcionalidade: Participar da comunidade do evento e moderar publicações

  Contexto:
    Dado que Jazz e Rock são eventos distintos

  @RN001
  Cenário: Editar a própria pergunta
    Dado que Ana publicou uma pergunta na conversa do Jazz
    Quando Ana corrige o texto da pergunta
    Então a conversa do Jazz exibe o texto atualizado com Ana como autora

  @RN001
  Cenário: Responder à conversa
    Dado que Ana publicou uma pergunta visível no Jazz
    Quando Bruno responde à pergunta como usuário identificado
    Então a resposta aparece na conversa da pergunta no Jazz com Bruno como autor

  @RN002
  Cenário: Identificar resposta oficial
    Dado que Lia integra a equipe autorizada do Jazz
    Quando Lia publica uma resposta oficial na conversa do Jazz
    Então a resposta de Lia aparece com a identificação oficial

  @RN002
  Cenário: Recusar identificação oficial indevida
    Dado que Rui integra somente a equipe do Rock
    Quando Rui tenta marcar sua resposta no Jazz como oficial
    Então a conversa do Jazz não exibe resposta oficial de Rui

  @RN003
  Cenário: Avaliar com presença confirmada
    Dado que há check-in registrado e não revertido no ingresso de Ana para o Jazz
    Quando Ana publica uma avaliação do Jazz
    Então a avaliação de Ana é publicada no Jazz

  @RN003
  Cenário: Recusar avaliação sem comparecimento
    Dado que Ana possui ingresso para o Jazz e não fez check-in
    Quando Ana tenta publicar uma avaliação do Jazz
    Então nenhuma avaliação de Ana é publicada no Jazz

  @RN003
  Cenário: Desconsiderar check-in revertido
    Dado que o único check-in de Ana no Jazz foi revertido pela portaria
    Quando Ana tenta publicar uma avaliação do Jazz
    Então nenhuma avaliação de Ana é publicada no Jazz

  @RN003 @RN007
  Cenário: Retirar avaliação publicada após reversão do check-in
    Dado que Ana e Bruno fizeram check-in no Jazz e publicaram as únicas avaliações do evento, com notas 3 e 5 respectivamente
    Quando a portaria reverte o check-in de Ana no Jazz
    Então a página do Jazz exibe apenas a avaliação de Bruno
    E a média pública passa de 4 para 5
    E a avaliação original de Ana permanece no histórico com sua nota e seu comentário

  @RN003
  Cenário: Desconsiderar presença em outro evento
    Dado que Ana fez check-in somente no Rock
    Quando Ana tenta publicar uma avaliação do Jazz
    Então nenhuma avaliação de Ana é publicada no Jazz

  @RN003
  Cenário: Vincular presença ao titular
    Dado que Bruno comprou para Ana o ingresso usado por ela no Jazz e Bruno não tem check-in nesse evento
    Quando Bruno tenta publicar sua avaliação do Jazz
    Então nenhuma avaliação de Bruno é publicada no Jazz

  @RN004
  Cenário: Impedir segunda avaliação do mesmo titular
    Dado que Ana tem dois ingressos com check-in no Jazz e já publicou uma avaliação do evento
    Quando Ana tenta criar uma segunda avaliação usando o outro ingresso
    Então o Jazz continua com uma única avaliação de Ana

  @RN005
  Cenário: Receber denúncia sem ocultar automaticamente
    Dado que há um comentário público de Ana no Jazz
    Quando Bruno denuncia o comentário pelo motivo conteúdo ofensivo
    Então a denúncia identifica o comentário e o motivo, fica disponível para análise e o comentário continua visível

  @RN006
  Cenário: Ocultar preservando o histórico
    Dado que Lia é moderadora do Jazz e há uma denúncia sobre um comentário público do evento
    Quando Lia oculta o comentário pelo motivo ofensa pessoal
    Então o comentário sai da consulta pública e o histórico preserva o conteúdo, a ação, Lia e o motivo

  @RN005
  Cenário: Avaliações não podem ser denunciadas
    Dado que Ana publicou uma avaliação no Jazz
    Então nem Bruno, nem a própria Ana, nem o organizador conseguem denunciá-la

  @RN006
  Cenário: Organizador responde a uma avaliação
    Dado que Ana publicou uma avaliação no Jazz
    Quando o organizador responde à avaliação de Ana
    Então a resposta do organizador fica vinculada à avaliação

  @RN006
  Cenário: Impedir moderação de avaliação por equipe de outro evento
    Dado que Ana publicou uma avaliação no Jazz
    Quando Rui tenta ocultar a avaliação de Ana no Jazz
    Então a avaliação de Ana continua pública e sem decisões

  @RN006
  Cenário: Impedir moderação por equipe de outro evento
    Dado que Rui modera apenas o Rock e há uma denúncia no Jazz
    Quando Rui tenta ocultar a publicação denunciada no Jazz
    Então a publicação continua visível e a denúncia aguarda decisão da equipe do Jazz

  @RN007
  Cenário: Recalcular média ao ocultar
    Dado que o Jazz tem duas avaliações visíveis de notas 3 e 5
    Quando a moderação oculta a avaliação de nota 5
    Então a média pública do Jazz passa de 4 para 3

  @RN007
  Cenário: Reincluir nota restaurada uma única vez
    Dado que o Jazz tem uma avaliação visível de nota 3 e uma oculta de nota 5
    Quando a equipe restaura a avaliação de nota 5
    Então a avaliação volta a ser pública e a média do Jazz passa a 4 com duas avaliações

  @RN007
  Cenário: Recalcular média após edição
    Dado que Ana e Bruno publicaram notas 3 e 5 no Jazz
    Quando Ana edita sua nota para 5
    Então a média passa a 5 e o Jazz continua com duas avaliações

  Cenário: Organizador responde sem abrir uma pergunta
    Dado que Ana publicou uma pergunta visível no Jazz
    Quando o organizador responde à pergunta de Ana
    Então sua resposta é registrada e ele não pode abrir uma pergunta

  Cenário: Ações na própria pergunta
    Dado que Ana publicou uma pergunta visível no Jazz
    Então Ana pode apagar sua pergunta e não pode responder ou denunciá-la

  Cenário: Recusar perguntas e comentários depois do término do evento
    Dado que o Jazz já terminou
    Então Ana não consegue perguntar nem comentar no Jazz

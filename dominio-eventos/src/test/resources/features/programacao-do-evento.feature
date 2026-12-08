# language: pt
Funcionalidade: Gestão da programação do evento

  Contexto:
    Dado que Lia organiza o evento cadastrado Festival, das 18h às 23h de 10 de julho
    E que Lia definiu os palcos Azul e Verde para o Festival

  @RN001
  Esquema do Cenário: Restringir a gestão da grade ao organizador do evento
    Dado que Lia salvou uma atração no rascunho do Festival
    Quando <pessoa> tenta <acao> a programação do Festival
    Então a operação é recusada e o rascunho permanece inalterado e sem publicação

    Exemplos:
      | pessoa                              | acao     |
      | Rui, organizador de outro evento    | editar   |
      | Rui, organizador de outro evento    | publicar |
      | Bia, participante                   | editar   |
      | Bia, participante                   | publicar |

  @RN001
  Cenário: Exigir um evento cadastrado
    Quando Lia tenta criar uma grade para um código de evento inexistente
    Então nenhuma grade é criada para esse código

  @RN002
  Esquema do Cenário: Validar os horários e o palco ao salvar
    Dado que a atração Sol ocupa o palco Azul das 18h às 19h
    Quando Lia tenta salvar Lua no palco <palco> das <inicio> às <fim>
    Então o resultado é <resultado>

    Exemplos:
      | palco | inicio | fim   | resultado                     |
      | Azul  | 18h30  | 20h   | conflito com Sol              |
      | Verde | 18h30  | 20h   | atração salva                 |
      | Azul  | 19h    | 23h   | atração salva                 |
      | Verde | 17h59  | 19h   | fora do intervalo do evento   |
      | Verde | 22h    | 23h01 | fora do intervalo do evento   |
      | Verde | 20h    | 20h   | duração inválida              |
      | Verde | 21h    | 20h   | duração inválida              |

  @RN002 @RN003
  Cenário: Revalidar a grade antes de publicar
    Dado que há uma grade publicada com atrações até as 20h
    E que Lia salvou no rascunho uma apresentação das 21h às 22h
    E que o término do evento foi antecipado para as 21h
    Quando Lia tenta publicar o rascunho
    Então a publicação é recusada e a página continua mostrando a versão anterior

  @RN003 @RN005
  Cenário: Exibir a primeira publicação ao abrir a página
    Dado que Lia salvou Lua às 20h no palco Verde e Sol às 18h no palco Azul
    E que nenhuma atração do rascunho aparece na página pública
    Quando Lia publica a programação e Bia abre a página do Festival
    Então Bia vê Sol antes de Lua, com o dia, o horário, o nome e o palco de cada atração
    E a lista aparece sem filtros, botão de consulta ou controles de edição

  @RN003 @RN004 @RN005
  Cenário: Mostrar as alterações juntas depois da republicação
    Dado que a versão publicada mostra Sol às 18h no palco Azul e Lua às 20h no palco Verde
    Quando Lia renomeia Sol para Sol Maior, muda sua apresentação para o palco Verde das 21h às 22h e salva o rascunho
    Então quem abre a página ainda vê Sol às 18h no palco Azul antes de Lua
    Quando Lia publica a alteração
    Então quem abre a página vê Lua às 20h antes de Sol Maior às 21h no palco Verde
    E a entrada antiga de Sol já não aparece

  @RN002 @RN004
  Cenário: Cancelar uma atração e aproveitar seu horário
    Dado que Sol está publicada no palco Azul das 18h às 19h
    Quando Lia cancela Sol no rascunho e adiciona Mar ao mesmo palco e horário
    Então Mar pode ser salva sem conflito
    Quando Lia publica essa grade
    Então a página mostra Sol como cancelada e Mar como ativa no palco Azul das 18h às 19h

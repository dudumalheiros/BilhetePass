insert into LOC_LOCAL (LOC_ID, LOC_NM, LOC_CAPACIDADE) values
  ('L1', 'Classic Hall', 500),
  ('L2', 'Teatro do Parque', 300),
  ('L3', 'Arena Pernambuco', 20000);

insert into EVE_EVENTO (EVE_ID, EVE_NM, EVE_DESCRICAO, EVE_CATEGORIA, EVE_CLASSIFICACAO_ETARIA, LOC_ID, EVE_INICIO, EVE_TERMINO, EVE_SITUACAO) values
  ('E1', 'Rock in Recife', 'Festival de rock no Classic Hall', 'FESTIVAL', 'DEZESSEIS_ANOS', 'L1', '2027-03-15T20:00:00', '2027-03-16T02:00:00', 'PUBLICADO'),
  ('E2', 'Samba na Praia', 'Roda de samba ao ar livre', 'SHOW', 'LIVRE', 'L2', '2027-04-20T18:00:00', '2027-04-20T23:00:00', 'RASCUNHO');

insert into LOT_LOTE (LOT_ID, LOT_NM, LOT_QT, LOT_PRECO, LOT_VIGENCIA_INICIO, LOT_VIGENCIA_FIM, EVE_ID, LOT_IX) values
  ('L1A', 'Pista', 300, 80.00, '2026-01-01T00:00:00', '2027-03-14T23:59:00', 'E1', 0),
  ('L1B', 'Cadeira', 200, 120.00, '2026-01-01T00:00:00', '2027-03-14T23:59:00', 'E1', 1),
  ('L2A', 'Único', 300, 50.00, '2027-02-01T00:00:00', '2027-04-19T23:59:00', 'E2', 0);

insert into PED_PEDIDO (PED_ID, PED_COMPRADOR, EVE_ID, CUP_CD, PED_DESCONTO, PED_CRIADO_EM, PED_SITUACAO, PED_FORMA_PAGAMENTO, PED_COBRANCA_PIX_GERADA) values
  (1, 'u', 'E1', null, 0.00, '2027-01-05T10:00:00Z', 'APROVADO', 'PIX', true),
  (2, 'u', 'E1', null, 0.00, '2027-01-06T11:00:00Z', 'AGUARDANDO_PAGAMENTO', null, false);

insert into ING_INGRESSO (ING_ID, LOT_ID, ING_CATEGORIA, ING_PRECO, ING_TITULAR_NM, ING_TITULAR_EMAIL, ING_CODIGO_VALIDACAO, ING_INVALIDO, PED_ID, ING_IX) values
  (1, 'L1A', null, 80.00, 'Eduardo', 'eduardo@exemplo.com', 'VAL-0001', false, 1, 0),
  (2, 'L1A', null, 80.00, 'Maria', 'maria@exemplo.com', 'VAL-0002', false, 1, 1),
  (3, 'L1B', null, 120.00, null, null, null, false, 2, 0);

insert into CHA_CHAMADO (CHA_ID, PED_ID, EVE_ID, CHA_COMPRADOR, CHA_ASSUNTO, CHA_TIPO, CHA_MOTIVO, CHA_SITUACAO, CHA_RESOLUCAO, CHA_DECISAO, CHA_VALOR_ESTORNADO, CHA_ABERTO_EM, CHA_DECIDIDO_EM) values
  ('C1', 1, 'E1', 'u', 'Dúvida sobre a identificação dos ingressos', 'DUVIDA', null, 'ABERTO', null, null, null, '2027-01-07T09:00:00Z', null),
  ('C2', 1, 'E1', 'u', 'Não poderei comparecer ao evento', 'REEMBOLSO', 'IMPOSSIBILIDADE_DE_COMPARECIMENTO', 'ABERTO', null, null, null, '2027-01-08T14:30:00Z', null);

insert into MSG_MENSAGEM (MSG_ID, CHA_ID, MSG_IX, MSG_AUTOR, MSG_TEXTO, MSG_ENVIADA_EM) values
  ('C1-1', 'C1', 0, 'u', 'Onde consulto o nome do titular de cada ingresso do meu pedido?', '2027-01-07T09:00:00Z'),
  ('C2-1', 'C2', 0, 'u', 'Tive um imprevisto de trabalho e não vou conseguir ir.', '2027-01-08T14:30:00Z');

insert into EQU_EQUIPE (EQU_USUARIO, EVE_ID) values
  ('a', 'E1'),
  ('a', 'E2');

alter table PED_PEDIDO alter column PED_ID restart with 3;
alter table ING_INGRESSO alter column ING_ID restart with 4;

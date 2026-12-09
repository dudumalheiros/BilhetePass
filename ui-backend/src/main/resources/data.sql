insert into LOC_LOCAL (LOC_ID, LOC_NM, LOC_CAPACIDADE) values
  ('L1', 'Classic Hall', 500),
  ('L2', 'Teatro do Parque', 300),
  ('L3', 'Arena Pernambuco', 20000);

insert into EVE_EVENTO (EVE_ID, EVE_NM, EVE_DESCRICAO, EVE_CATEGORIA, EVE_CLASSIFICACAO_ETARIA, LOC_ID, EVE_INICIO, EVE_TERMINO, EVE_SITUACAO) values
  ('E1', 'Rock in Recife', 'Festival de rock no Classic Hall', 'FESTIVAL', 'DEZESSEIS_ANOS', 'L1', '2027-03-15T20:00:00', '2027-03-16T02:00:00', 'PUBLICADO'),
  ('E2', 'Samba na Praia', 'Roda de samba ao ar livre', 'SHOW', 'LIVRE', 'L2', '2027-04-20T18:00:00', '2027-04-20T23:00:00', 'RASCUNHO');

insert into LOT_LOTE (LOT_ID, LOT_NM, LOT_QT, LOT_PRECO, LOT_VIGENCIA_INICIO, LOT_VIGENCIA_FIM, EVE_ID, LOT_IX) values
  ('L1A', '1º lote - Pista', 300, 80.00, '2026-01-01T00:00:00', '2027-03-14T23:59:00', 'E1', 0),
  ('L1B', '1º lote - Cadeira', 200, 120.00, '2026-01-01T00:00:00', '2027-03-14T23:59:00', 'E1', 1),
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

-- Evento já encerrado, com vendas aprovadas, para demonstrar o repasse financeiro.
insert into EVE_EVENTO (EVE_ID, EVE_NM, EVE_DESCRICAO, EVE_CATEGORIA, EVE_CLASSIFICACAO_ETARIA, LOC_ID, EVE_INICIO, EVE_TERMINO, EVE_SITUACAO) values
  ('E3', 'Festival de Verão', 'Festival encerrado, usado na demonstração do repasse', 'FESTIVAL', 'LIVRE', 'L2', '2026-10-09T18:00:00', '2026-10-10T02:00:00', 'PUBLICADO');

insert into LOT_LOTE (LOT_ID, LOT_NM, LOT_QT, LOT_PRECO, LOT_VIGENCIA_INICIO, LOT_VIGENCIA_FIM, EVE_ID, LOT_IX) values
  ('L3A', 'Geral', 100, 100.00, '2026-06-01T00:00:00', '2026-10-08T23:59:00', 'E3', 0);

insert into PED_PEDIDO (PED_ID, PED_COMPRADOR, EVE_ID, CUP_CD, PED_DESCONTO, PED_CRIADO_EM, PED_SITUACAO, PED_FORMA_PAGAMENTO, PED_COBRANCA_PIX_GERADA) values
  (3, 'u', 'E3', null, 0.00, '2026-08-01T10:00:00Z', 'APROVADO', 'PIX', true);

insert into ING_INGRESSO (ING_ID, LOT_ID, ING_CATEGORIA, ING_PRECO, ING_TITULAR_NM, ING_TITULAR_EMAIL, ING_CODIGO_VALIDACAO, ING_INVALIDO, PED_ID, ING_IX) values
  (4, 'L3A', null, 100.00, 'Eduardo', 'eduardo@exemplo.com', 'VAL-0004', false, 3, 0),
  (5, 'L3A', null, 100.00, 'Maria', 'maria@exemplo.com', 'VAL-0005', false, 3, 1);

insert into EQU_EQUIPE (EQU_USUARIO, EVE_ID) values
  ('a', 'E3');

-- Lote esgotado para demonstrar a fila de espera: as duas unidades já foram vendidas ao comprador "m".
insert into LOT_LOTE (LOT_ID, LOT_NM, LOT_QT, LOT_PRECO, LOT_VIGENCIA_INICIO, LOT_VIGENCIA_FIM, EVE_ID, LOT_IX) values
  ('L1C', '1º lote - Camarote', 2, 300.00, '2026-01-01T00:00:00', '2027-03-14T23:59:00', 'E1', 2);

insert into PED_PEDIDO (PED_ID, PED_COMPRADOR, EVE_ID, CUP_CD, PED_DESCONTO, PED_CRIADO_EM, PED_SITUACAO, PED_FORMA_PAGAMENTO, PED_COBRANCA_PIX_GERADA) values
  (4, 'm', 'E1', null, 0.00, '2026-12-01T10:00:00Z', 'APROVADO', 'PIX', true);

insert into ING_INGRESSO (ING_ID, LOT_ID, ING_CATEGORIA, ING_PRECO, ING_TITULAR_NM, ING_TITULAR_EMAIL, ING_CODIGO_VALIDACAO, ING_INVALIDO, PED_ID, ING_IX) values
  (6, 'L1C', null, 300.00, 'Maria', 'm@exemplo.com', 'VAL-0006', false, 4, 0),
  (7, 'L1C', null, 300.00, 'Bruno', 'bruno@exemplo.com', 'VAL-0007', false, 4, 1);

alter table PED_PEDIDO alter column PED_ID restart with 5;
alter table ING_INGRESSO alter column ING_ID restart with 8;

-- Locação de espaços: catálogo de espaços disponíveis.
insert into ESP_ESPACO (ESP_ID, ESP_NM, ESP_CIDADE, ESP_CAPACIDADE, ESP_VALOR_HORA) values
  ('ESP1', 'Teatro Central', 'Recife', 300, 150.00),
  ('ESP2', 'Galpão Cultural', 'Olinda', 800, 400.00),
  ('ESP3', 'Arena Beira-Mar', 'Recife', 5000, 1200.00);

-- Comunicação: o usuário u segue o organizador a e recebeu um comunicado com enquete do lote Pista.
insert into SGM_SEGUIMENTO (SGM_ID, SGM_SEGUIDOR, SGM_ORGANIZADOR, SGM_DESDE) values
  (1, 'u', 'a', '2027-01-02T10:00:00Z');

insert into CMN_COMUNICADO (CMN_ID, EVE_ID, LOT_ID, CMN_AUDIENCIA, CMN_AUTOR, CMN_ASSUNTO, CMN_TEXTO, CMN_ENVIADO_EM) values
  (1, 'E1', 'L1A', 'LOTE', 'a', 'Atração extra do Rock in Recife', 'Queremos saber qual atração extra você prefere no palco principal.', '2027-01-10T12:00:00Z');

insert into DST_DESTINATARIO (CMN_ID, DST_USUARIO) values
  (1, 'u');

insert into ENQ_OPCAO (CMN_ID, ENQ_IX, ENQ_TEXTO) values
  (1, 0, 'Banda de rock alternativo'),
  (1, 1, 'Orquestra de metais');

alter table SGM_SEGUIMENTO alter column SGM_ID restart with 2;
alter table CMN_COMUNICADO alter column CMN_ID restart with 2;

insert into MDR_MODELO_RESPOSTA (MDR_TITULO, MDR_TIPO, MDR_TEXTO, MDR_ATIVO) values
  ('Horário de abertura dos portões', 'DUVIDA', 'Os portões abrem duas horas antes do início do evento. Recomendamos chegar com antecedência e levar um documento com foto.', true),
  ('Prazo do estorno', 'REEMBOLSO', 'O reembolso aprovado é estornado na mesma forma de pagamento usada na compra em até 7 dias úteis.', true),
  ('Reembolso fora do prazo', 'REEMBOLSO', 'Pela política da plataforma, solicitações feitas a menos de dois dias do evento não geram reembolso.', false);

insert into PAT_PATROCINADOR (PAT_RAZAO_SOCIAL, PAT_NOME_FANTASIA, PAT_CNPJ, PAT_COTA, PAT_SITE, PAT_ATIVO) values
  ('Cervejaria Recife Indústria e Comércio Ltda', 'Cervejaria Recife', '11222333000181', 'OURO', 'https://cervejariarecife.com.br', true),
  ('Banco do Mangue S.A.', 'Banco do Mangue', '45678912000155', 'PRATA', null, true);

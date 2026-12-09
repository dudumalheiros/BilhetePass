import { inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { forkJoin, map, of, switchMap } from 'rxjs';
import { ServicoAutenticacao } from '../../d5';
import { Pesquisa, idUrl } from './pagina-operacao';
import { Evento, Lote, Periodo, Dinheiro, EventoPesquisaRecurso } from '../eventos/evento/evento';

/** Única categoria especial: é o nome que vendas usa para cobrar metade do preço. */
export const MEIA_ENTRADA = 'Meia-entrada';

export const AUT = 'backend/atendimento/autorizacao-de-categoria-especial';
export const PUB = 'backend/comunidade/publicacao';
export const DEN = 'backend/comunidade/denuncia';
export interface Tipo {
  codigo: string;
  nome: string;
}
export interface Campanha {
  identificador: string;
  tipoDesconto: 'VALOR' | 'PERCENTUAL';
  percentualDesconto: number | null;
  valorDesconto: Dinheiro | null;
  limiteDeUsos: number;
  usos: number;
  ativo: boolean;
  vigencia: Periodo;
}
export type LoteOferta = Lote & { codigoTipo: string; encerrado: boolean };
export type Oferta = Omit<Evento, 'lotes' | 'cupons'> & {
  tipos: Tipo[];
  lotes: LoteOferta[];
  cupons: Campanha[];
  cotaCortesias: number;
  cortesiasEmitidas: number;
};
export const ofertaUrl = (id: string) => 'backend/eventos/evento/' + idUrl(id) + '/oferta';
export const resolverOferta: ResolveFn<Oferta> = (r) =>
  inject(HttpClient).get<Oferta>(ofertaUrl(r.paramMap.get('identificador')!));

export interface Solicitacao {
  identificador: string;
  comprador: string;
  evento: string;
  categoria: string;
  situacao: string;
  inicio: string | null;
  vencimento: string | null;
}
export interface DetalheAut {
  agregado: {
    identificador: string;
    comprador: string;
    evento: string;
    categoria: string;
    referenciaComprovante: string;
    decisao: null | {
      responsavel: string;
      motivoRecusa: string | null;
      vigencia: null | { inicio: string; vencimento: string };
    };
  };
}
export interface Post {
  identificador: string;
  evento: string;
  tipo: string;
  autor: string;
  texto: string;
  respostaA: number | null;
  nota: number | null;
  oficial: boolean;
}
/** Avaliação ocultada pela equipe do evento, que pode restaurá-la. */
export interface AvaliacaoOculta {
  identificador: string;
  autor: string;
  nota: number;
  comentario: string;
}
export interface Denuncia {
  identificador: string;
  evento: string;
  publicacao: number;
  texto: string;
  denunciante: string;
  motivo: string;
  decisao: string | null;
}
export interface Historico {
  texto: string;
  presencaRevertida: boolean;
  historico: { acao: string; motivo: string; responsavel: string; instante: string }[];
}
export interface DetalheDenuncia {
  detalhe: {
    agregado: {
      identificador: string;
      denunciante: string;
      motivo: string;
      decisao: string | null;
    };
  };
  publicacao: Historico;
}
export const resolverHistorico: ResolveFn<DetalheDenuncia> = (r) => {
  const http = inject(HttpClient),
    url = DEN + '/' + idUrl(r.paramMap.get('identificador')!);
  return forkJoin({
    detalhe: http.get<DetalheDenuncia['detalhe']>(url + '/alteracao'),
    publicacao: http.get<Historico>(url + '/historico'),
  });
};
interface Participacao {
  organizador: boolean;
  /** O término do evento já passou: não aceita perguntas nem comentários novos. */
  encerrado: boolean;
  equipe: boolean;
  compareceu: boolean;
}
interface Avaliacao {
  identificador: string;
  nota: number;
  comentario: string;
  visivel: boolean;
}
function pesquisa<T>(http: HttpClient, url: string, r: ActivatedRouteSnapshot) {
  const params: Record<string, string> = {
    indicePagina: r.queryParamMap.get('indicePagina') || '0',
    tamanhoPagina: '10',
  };
  const evento = r.queryParamMap.get('evento');
  if (evento) params['evento'] = evento;
  return http.get<Pesquisa<T>>(url + '/pesquisa', { params });
}
/** Eventos publicados que ainda não terminaram: os únicos que aceitam solicitação de meia-entrada. */
export function eventosNaoEncerrados() {
  return inject(HttpClient)
    .get<EventoPesquisaRecurso>('backend/eventos/evento/pesquisa', {
      params: { situacao: 'PUBLICADO', indicePagina: '0', tamanhoPagina: '100' },
    })
    .pipe(
      map((r) =>
        r.resultado.projecoes
          .filter((e) => new Date(e.termino).getTime() > Date.now())
          .map(({ identificador, nome }) => ({ identificador, nome })),
      ),
    );
}
/** Autorizações de meia-entrada do usuário para um evento, para a tela de reserva. */
export function solicitacoesDoEvento(http: HttpClient, evento: string) {
  return http
    .get<Pesquisa<Solicitacao>>(AUT + '/pesquisa', {
      params: { evento, indicePagina: '0', tamanhoPagina: '50' },
    })
    .pipe(map((r) => r.resultado.projecoes.filter((s) => s.categoria === MEIA_ENTRADA)));
}
export const resolverSolicitacoes: ResolveFn<Pesquisa<Solicitacao>> = (r) =>
  pesquisa(inject(HttpClient), AUT, r);
export const resolverDenuncias: ResolveFn<Pesquisa<Denuncia>> = (r) =>
  pesquisa(inject(HttpClient), DEN, r);
function participacao(http: HttpClient, id: string) {
  return http.get<Participacao>(PUB + '/evento/' + idUrl(id) + '/participacao');
}
export const resolverAut: ResolveFn<{ detalhe: DetalheAut; permissoes: Participacao }> = (r) => {
  const http = inject(HttpClient);
  return http
    .get<DetalheAut>(AUT + '/' + idUrl(r.paramMap.get('identificador')!) + '/alteracao')
    .pipe(
      switchMap((detalhe) =>
        forkJoin({ detalhe: of(detalhe), permissoes: participacao(http, detalhe.agregado.evento) }),
      ),
    );
};
export interface Conversa {
  eventos: { identificador: string; nome: string }[];
  eventoIndisponivel: boolean;
  lista: Pesquisa<Post>;
  evento: string;
  media: { media: number | null };
  minha: Avaliacao | null;
  permissoes: Participacao;
}
export function eventosPublicados() {
  return inject(HttpClient).get<Conversa['eventos']>(PUB + '/eventos');
}

export const resolverConversa: ResolveFn<Conversa> = (r) => {
  const http = inject(HttpClient),
    auth = inject(ServicoAutenticacao);
  const solicitado = r.queryParamMap.get('evento') || '';
  return forkJoin({
    logado: auth.verificarSeNecessario(),
    eventos: eventosPublicados(),
  }).pipe(
    switchMap(({ logado, eventos }) => {
      const evento = eventos.find((e) => e.identificador === solicitado)?.identificador || '';
      const prefixo = PUB + '/evento/' + idUrl(evento);
      return forkJoin({
        eventos: of(eventos),
        evento: of(evento),
        eventoIndisponivel: of(!!solicitado && !evento),
        lista: evento
          ? pesquisa<Post>(http, PUB, r)
          : of({
              consulta: { indicePagina: 0, tamanhoPagina: 10 },
              resultado: { projecoes: [], total: 0 },
            }),
        media: evento
          ? http.get<{ media: number | null }>(prefixo + '/media')
          : of({ media: null }),
        minha:
          logado && evento ? http.get<Avaliacao | null>(prefixo + '/minha-avaliacao') : of(null),
        permissoes:
          logado && evento ? participacao(http, evento) : of({ equipe: false, compareceu: false, organizador: false, encerrado: false }),
      });
    }),
  );
};

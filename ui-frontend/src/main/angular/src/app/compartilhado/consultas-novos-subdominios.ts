import { inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Pesquisa } from './pagina-operacao';

export const COMUNICADO = 'backend/comunicacao/comunicado';
export const SEGUIMENTO = 'backend/comunicacao/seguimento';
export const REPASSE = 'backend/financeiro/repasse';
export const LOCACAO = 'backend/espacos/locacao';

function lista<T>(http: HttpClient, url: string, r: ActivatedRouteSnapshot) {
  return http.get<Pesquisa<T>>(url + '/pesquisa', {
    params: { indicePagina: r.queryParamMap.get('indicePagina') || '0', tamanhoPagina: '10' },
  });
}

export interface Comunicado {
  identificador: string;
  evento: string;
  lote: string | null;
  audiencia: 'LOTE' | 'SEGUIDORES';
  autor: string;
  assunto: string;
  texto: string;
  destinatarios: number;
  enquete: boolean;
  enviadoEm: string;
}
export interface DetalheComunicado {
  evento: string;
  lote: string | null;
  audiencia: string;
  autor: string;
  assunto: string;
  texto: string;
  enviadoEm: string;
  destinatarios: number;
  opcoes: string[];
  apuracao: number[];
  meuVoto: number | null;
  podeVotar: boolean;
}
export interface Organizador {
  usuario: string;
  seguindo: boolean;
}
export interface PaginaComunicacao {
  lista: Pesquisa<Comunicado>;
  organizadores: Organizador[];
}
export const resolverComunicacao: ResolveFn<PaginaComunicacao> = (r) => {
  const http = inject(HttpClient);
  return forkJoin({
    lista: lista<Comunicado>(http, COMUNICADO, r),
    organizadores: http.get<Organizador[]>(SEGUIMENTO + '/organizadores'),
  });
};

export interface Repasse {
  identificador: string;
  evento: string;
  organizador: string;
  chavePix: string;
  bruto: number;
  taxa: number;
  liquido: number;
  situacao: 'SOLICITADO' | 'PAGO' | 'RECUSADO';
  solicitadoEm: string;
  protocolo: string | null;
  motivoRecusa: string | null;
}
export interface EventoRepassavel {
  identificador: string;
  nome: string;
  termino: string;
  arrecadacao: number;
  liberadoEm: string;
  liberado: boolean;
}
export interface PaginaRepasse {
  lista: Pesquisa<Repasse>;
  eventos: EventoRepassavel[];
}
export const resolverRepasses: ResolveFn<PaginaRepasse> = (r) => {
  const http = inject(HttpClient);
  return forkJoin({
    lista: lista<Repasse>(http, REPASSE, r),
    eventos: http.get<EventoRepassavel[]>(REPASSE + '/eventos'),
  });
};

export interface Espaco {
  codigo: string;
  nome: string;
  cidade: string;
  capacidade: number;
  valorHora: number;
}
export interface Locacao {
  identificador: string;
  espaco: string;
  locatario: string;
  finalidade: string;
  publico: number;
  inicio: string;
  fim: string;
  valor: number;
  situacao: 'AGUARDANDO_PAGAMENTO' | 'CONFIRMADA' | 'CANCELADA';
  solicitadaEm: string;
  protocolo: string | null;
  reembolso: number;
}
export interface PaginaLocacao {
  lista: Pesquisa<Locacao>;
  espacos: Espaco[];
}
export const resolverLocacoes: ResolveFn<PaginaLocacao> = (r) => {
  const http = inject(HttpClient);
  return forkJoin({
    lista: lista<Locacao>(http, LOCACAO, r),
    espacos: http.get<Espaco[]>(LOCACAO + '/espacos'),
  });
};

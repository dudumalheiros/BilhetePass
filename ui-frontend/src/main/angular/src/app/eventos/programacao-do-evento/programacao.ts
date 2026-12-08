import { inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ResolveFn } from '@angular/router';
import { forkJoin, map } from 'rxjs';
import { idUrl } from '../../compartilhado/pagina-operacao';
import { Oferta, ofertaUrl } from '../../compartilhado/consultas';

export const PROGRAMACAO = 'backend/eventos/programacao-do-evento';

export const programacaoUrl = (evento: string) => PROGRAMACAO + '/' + idUrl(evento);

export interface Apresentacao {
  codigo: string;
  nome: string;
  palco: string;
  inicio: string;
  fim: string;
  cancelada: boolean;
}

export interface GradeProgramacao {
  palcos: string[];
  apresentacoes: Apresentacao[];
}

export interface EventoDaProgramacao {
  identificador: string;
  nome: string;
  inicio: string;
  termino: string;
}

/** Dados iniciais da rota de edição: o evento, o rascunho e a versão que o participante vê. */
export interface Rascunho {
  evento: EventoDaProgramacao;
  rascunho: GradeProgramacao;
  publicada: Apresentacao[];
}

export function programacaoPublicada(http: HttpClient, evento: string) {
  return http.get<Apresentacao[]>(programacaoUrl(evento) + '/publicada');
}

export const resolverRascunho: ResolveFn<Rascunho> = (rota) => {
  const http = inject(HttpClient);
  const evento = rota.paramMap.get('identificador')!;
  return forkJoin({
    evento: http.get<Oferta>(ofertaUrl(evento)).pipe(
      map(({ identificador, nome, inicio, termino }) => ({ identificador, nome, inicio, termino })),
    ),
    rascunho: http.get<GradeProgramacao>(programacaoUrl(evento) + '/rascunho'),
    publicada: programacaoPublicada(http, evento),
  });
};

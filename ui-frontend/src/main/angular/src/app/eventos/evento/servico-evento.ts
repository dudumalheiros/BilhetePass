import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { Evento, EventoPesquisaRecurso, EventoRecurso, LocalProjecao } from './evento';

const CAMINHO = 'backend/eventos/evento';

@Injectable({ providedIn: 'root' })
export class ServicoEvento {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<EventoPesquisaRecurso> {
    let params = new HttpParams();
    for (const [chave, valor] of Object.entries(parametros)) {
      if (valor !== '') {
        params = params.set(chave, valor);
      }
    }

    return this.http.get<EventoPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params });
  }

  locais(): Observable<LocalProjecao[]> {
    return this.http.get<LocalProjecao[]>(`${CAMINHO}/locais`);
  }

  alteracao(identificador: string): Observable<EventoRecurso> {
    return this.http.get<EventoRecurso>(`${CAMINHO}/${identificador}/alteracao`);
  }

  exclusao(identificador: string): Observable<EventoRecurso> {
    return this.http.get<EventoRecurso>(`${CAMINHO}/${identificador}/exclusao`);
  }

  incluir(evento: Evento): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/incluir`, evento);
  }

  alterar(evento: Evento): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${evento.identificador}/alterar`, evento);
  }

  excluir(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/excluir`, {});
  }

  publicar(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/publicar`, {});
  }

  reagendar(identificador: string, novoInicio: string, novoTermino: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/reagendar`, { novoInicio, novoTermino });
  }

  cancelar(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/cancelar`, {});
  }
}

export const resolvedorLocais: ResolveFn<LocalProjecao[]> = () => inject(ServicoEvento).locais();

export const resolvedorPesquisa: ResolveFn<EventoPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoEvento).pesquisa(parametros);
};

export const resolvedorAlteracao: ResolveFn<EventoRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoEvento).alteracao(rota.paramMap.get('identificador')!);

export const resolvedorExclusao: ResolveFn<EventoRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoEvento).exclusao(rota.paramMap.get('identificador')!);

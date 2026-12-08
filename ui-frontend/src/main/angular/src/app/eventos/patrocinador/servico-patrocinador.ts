import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { Patrocinador, PatrocinadorPesquisaRecurso, PatrocinadorRecurso } from './patrocinador';

const CAMINHO = 'backend/eventos/patrocinador';

@Injectable({ providedIn: 'root' })
export class ServicoPatrocinador {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<PatrocinadorPesquisaRecurso> {
    let params = new HttpParams().set('ordenacao', 'NOME_FANTASIA').set('tamanhoPagina', '50');
    for (const [chave, valor] of Object.entries(parametros)) {
      if (valor !== '') {
        params = params.set(chave, valor);
      }
    }

    return this.http.get<PatrocinadorPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params });
  }

  alteracao(identificador: string): Observable<PatrocinadorRecurso> {
    return this.http.get<PatrocinadorRecurso>(`${CAMINHO}/${identificador}/alteracao`);
  }

  incluir(patrocinador: Patrocinador): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/incluir`, patrocinador);
  }

  alterar(patrocinador: Patrocinador): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${patrocinador.identificador}/alterar`, patrocinador);
  }

  excluir(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/excluir`, {});
  }
}

export const resolvedorPesquisa: ResolveFn<PatrocinadorPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoPatrocinador).pesquisa(parametros);
};

export const resolvedorAlteracao: ResolveFn<PatrocinadorRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoPatrocinador).alteracao(rota.paramMap.get('identificador')!);

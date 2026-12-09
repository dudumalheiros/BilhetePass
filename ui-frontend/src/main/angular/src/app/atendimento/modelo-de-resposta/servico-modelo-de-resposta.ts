import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { ModeloDeResposta, ModeloDeRespostaPesquisaRecurso, ModeloDeRespostaRecurso } from './modelo-de-resposta';

const CAMINHO = 'backend/atendimento/modelo-de-resposta';

@Injectable({ providedIn: 'root' })
export class ServicoModeloDeResposta {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<ModeloDeRespostaPesquisaRecurso> {
    let params = new HttpParams().set('ordenacao', 'TITULO').set('tamanhoPagina', '50');
    for (const [chave, valor] of Object.entries(parametros)) {
      if (valor !== '') {
        params = params.set(chave, valor);
      }
    }

    return this.http.get<ModeloDeRespostaPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params });
  }

  alteracao(identificador: string): Observable<ModeloDeRespostaRecurso> {
    return this.http.get<ModeloDeRespostaRecurso>(`${CAMINHO}/${identificador}/alteracao`);
  }

  incluir(modelo: ModeloDeResposta): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/incluir`, modelo);
  }

  alterar(modelo: ModeloDeResposta): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${modelo.identificador}/alterar`, modelo);
  }

  excluir(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/excluir`, {});
  }
}

export const resolvedorPesquisa: ResolveFn<ModeloDeRespostaPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoModeloDeResposta).pesquisa(parametros);
};

export const resolvedorAlteracao: ResolveFn<ModeloDeRespostaRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoModeloDeResposta).alteracao(rota.paramMap.get('identificador')!);

import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { FilaEsperaPesquisaRecurso } from './fila-espera';

const CAMINHO = 'backend/vendas/fila-espera';

@Injectable({ providedIn: 'root' })
export class ServicoFilaEspera {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<FilaEsperaPesquisaRecurso> {
    let params = new HttpParams();
    for (const [chave, valor] of Object.entries(parametros)) {
      if (valor !== '') {
        params = params.set(chave, valor);
      }
    }
    return this.http.get<FilaEsperaPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params });
  }

  entrar(lote: string): Observable<{ identificador: string }> {
    return this.http.post<{ identificador: string }>(`${CAMINHO}/entrar`, { lote });
  }

  posicao(identificador: string): Observable<{ posicao: number }> {
    return this.http.get<{ posicao: number }>(`${CAMINHO}/${identificador}/posicao`);
  }

  aceitar(identificador: string): Observable<{ identificador: string }> {
    return this.http.post<{ identificador: string }>(`${CAMINHO}/${identificador}/aceitar`, {});
  }

  sair(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/sair`, {});
  }

  recusar(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/recusar`, {});
  }
}

export const resolvedorPesquisa: ResolveFn<FilaEsperaPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoFilaEspera).pesquisa(parametros);
};

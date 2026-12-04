import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { ChamadoPesquisaRecurso, ChamadoRecurso, MotivoReembolso, TipoChamado } from './chamado';

const CAMINHO = 'backend/atendimento/chamado';

@Injectable({ providedIn: 'root' })
export class ServicoChamado {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<ChamadoPesquisaRecurso> {
    let params = new HttpParams();
    for (const [chave, valor] of Object.entries(parametros)) {
      if (valor !== '') {
        params = params.set(chave, valor);
      }
    }

    return this.http.get<ChamadoPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params });
  }

  visualizacao(identificador: string): Observable<ChamadoRecurso> {
    return this.http.get<ChamadoRecurso>(`${CAMINHO}/${identificador}/visualizacao`);
  }

  abrir(
    identificador: string,
    pedido: string,
    assunto: string,
    tipo: TipoChamado,
    motivo: MotivoReembolso | null,
    texto: string,
  ): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/abrir`, { identificador, pedido, assunto, tipo, motivo, texto });
  }

  responder(identificador: string, texto: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/responder`, { texto });
  }

  encerrar(identificador: string, texto: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/encerrar`, { texto });
  }

  aprovarReembolso(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/aprovar-reembolso`, {});
  }

  recusarReembolso(identificador: string, texto: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/recusar-reembolso`, { texto });
  }
}

export const resolvedorPesquisa: ResolveFn<ChamadoPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoChamado).pesquisa(parametros);
};

export const resolvedorVisualizacao: ResolveFn<ChamadoRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoChamado).visualizacao(rota.paramMap.get('identificador')!);

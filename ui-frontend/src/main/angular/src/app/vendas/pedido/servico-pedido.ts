import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { EventoPesquisaRecurso } from '../../eventos/evento/evento';
import { LoteDisponivel, PedidoPesquisaRecurso, PedidoRecurso, Selecao } from './pedido';

const CAMINHO = 'backend/vendas/pedido';

function paraParametros(parametros: Record<string, string>): HttpParams {
  let params = new HttpParams();
  for (const [chave, valor] of Object.entries(parametros)) {
    if (valor !== '') {
      params = params.set(chave, valor);
    }
  }
  return params;
}

@Injectable({ providedIn: 'root' })
export class ServicoPedido {
  private readonly http = inject(HttpClient);

  pesquisa(parametros: Record<string, string>): Observable<PedidoPesquisaRecurso> {
    return this.http.get<PedidoPesquisaRecurso>(`${CAMINHO}/pesquisa`, { params: paraParametros(parametros) });
  }

  eventosPublicados(): Observable<EventoPesquisaRecurso> {
    return this.http.get<EventoPesquisaRecurso>('backend/eventos/evento/pesquisa', {
      params: paraParametros({ situacao: 'PUBLICADO' }),
    });
  }

  lotes(evento: string): Observable<LoteDisponivel[]> {
    return this.http.get<LoteDisponivel[]>(`${CAMINHO}/evento/${evento}/lotes`);
  }

  visualizacao(identificador: string): Observable<PedidoRecurso> {
    return this.http.get<PedidoRecurso>(`${CAMINHO}/${identificador}/visualizacao`);
  }

  reservar(selecoes: Selecao[]): Observable<{ identificador: string }> {
    return this.http.post<{ identificador: string }>(`${CAMINHO}/reservar`, { selecoes });
  }

  informarTitular(identificador: string, ingresso: number, nome: string, contato: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/titular`, { ingresso, nome, contato });
  }

  aplicarCupom(identificador: string, codigo: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/cupom`, { codigo });
  }

  pagarComCartao(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/pagar-cartao`, {});
  }

  gerarCobrancaPix(identificador: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/gerar-pix`, {});
  }

  simular(identificador: string, resultado: 'cartao-aprovado' | 'cartao-recusado' | 'pix-confirmado'): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${identificador}/simulacao/${resultado}`, {});
  }
}

export const resolvedorPesquisa: ResolveFn<PedidoPesquisaRecurso> = (rota: ActivatedRouteSnapshot) => {
  const parametros: Record<string, string> = {};
  for (const [chave, valor] of Object.entries(rota.queryParams)) {
    parametros[chave] = String(valor);
  }

  return inject(ServicoPedido).pesquisa(parametros);
};

export const resolvedorVisualizacao: ResolveFn<PedidoRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoPedido).visualizacao(rota.paramMap.get('identificador')!);

export const resolvedorEventos: ResolveFn<EventoPesquisaRecurso> = () => inject(ServicoPedido).eventosPublicados();

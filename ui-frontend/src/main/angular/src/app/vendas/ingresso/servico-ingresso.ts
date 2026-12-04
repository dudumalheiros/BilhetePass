import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, ResolveFn } from '@angular/router';
import { Observable } from 'rxjs';
import { IngressoProjecao, IngressoRecurso, LeituraRecurso } from './ingresso';

const CAMINHO = 'backend/vendas/pedido';

@Injectable({ providedIn: 'root' })
export class ServicoIngresso {
  private readonly http = inject(HttpClient);

  meusIngressos(): Observable<IngressoProjecao[]> {
    return this.http.get<IngressoProjecao[]>(`${CAMINHO}/meus-ingressos`);
  }

  participantes(evento: string): Observable<IngressoProjecao[]> {
    return this.http.get<IngressoProjecao[]>(`${CAMINHO}/evento/${evento}/participantes`);
  }

  consultar(pedido: string, ingresso: number): Observable<IngressoRecurso> {
    return this.http.get<IngressoRecurso>(`${CAMINHO}/${pedido}/ingressos/${ingresso}`);
  }

  corrigirTitular(pedido: string, ingresso: number, nome: string, contato: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${pedido}/ingressos/${ingresso}/corrigir-titular`, { nome, contato });
  }

  transferir(pedido: string, ingresso: number, nome: string, contato: string): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${pedido}/ingressos/${ingresso}/transferir`, { nome, contato });
  }

  cancelar(pedido: string, ingresso: number): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/${pedido}/ingressos/${ingresso}/cancelar`, {});
  }

  registrarCheckin(codigo: string): Observable<LeituraRecurso> {
    return this.http.post<LeituraRecurso>(`${CAMINHO}/checkin`, { codigo });
  }

  reverterCheckin(codigo: string, confirmado: boolean): Observable<void> {
    return this.http.post<void>(`${CAMINHO}/checkin/reverter`, { codigo, confirmado });
  }
}

export const resolvedorMeusIngressos: ResolveFn<IngressoProjecao[]> = () => inject(ServicoIngresso).meusIngressos();

export const resolvedorIngresso: ResolveFn<IngressoRecurso> = (rota: ActivatedRouteSnapshot) =>
  inject(ServicoIngresso).consultar(rota.paramMap.get('pedido')!, Number(rota.paramMap.get('ingresso')));

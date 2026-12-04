import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ServicoAutenticacao } from '../../../../d5';
import {
  classeSeloPedido,
  PedidoAutorizacoes,
  PedidoPesquisaRecurso,
  PedidoProjecao,
  ROTULOS_FORMA,
  ROTULOS_SITUACAO,
  SITUACOES,
  SituacaoPedido,
} from '../pedido';
import { ServicoPedido } from '../servico-pedido';

@Component({
  selector: 'app-pedido-pesquisa',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ServicoPedido);
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);

  protected readonly situacoes = SITUACOES;
  protected readonly rotulosSituacao = ROTULOS_SITUACAO;
  protected readonly rotulosForma = ROTULOS_FORMA;
  protected readonly classeSelo = classeSeloPedido;
  protected readonly projecoes = signal<PedidoProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly situacao = signal<SituacaoPedido | ''>('');

  constructor() {
    const recurso = this.rota.snapshot.data['recurso'] as PedidoPesquisaRecurso;
    this.aplicar(recurso);
    this.situacao.set(recurso.consulta.situacao ?? '');
  }

  protected podeReservar(): boolean {
    return this.servicoAutenticacao.autorizacoesDe<PedidoAutorizacoes>('pedido')?.reservar === true;
  }

  protected pesquisar() {
    this.servico.pesquisa({ situacao: this.situacao() }).subscribe(recurso => this.aplicar(recurso));
  }

  private aplicar(recurso: PedidoPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
  }
}

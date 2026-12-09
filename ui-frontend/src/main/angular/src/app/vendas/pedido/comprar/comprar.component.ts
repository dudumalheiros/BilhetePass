import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { EventoPesquisaRecurso, EventoProjecao, ROTULOS_CATEGORIA } from '../../../eventos/evento/evento';
import { ServicoFilaEspera } from '../../fila-espera/servico-fila-espera';
import { LoteDisponivel, Selecao } from '../pedido';
import { ServicoPedido } from '../servico-pedido';
import { HttpClient } from '@angular/common/http';
import { ListaProgramacaoComponent } from '../../../eventos/programacao-do-evento/lista/lista-programacao.component';
import { Apresentacao, programacaoPublicada } from '../../../eventos/programacao-do-evento/programacao';
import { MEIA_ENTRADA, Solicitacao, solicitacoesDoEvento } from '../../../compartilhado/consultas';

const MAXIMO_POR_LOTE = 10;

@Component({
  selector: 'app-pedido-comprar',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink, ListaProgramacaoComponent],
  templateUrl: './comprar.component.html',
  styleUrl: './comprar.component.scss',
})
export class ComprarComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoPedido);
  private readonly servicoFila = inject(ServicoFilaEspera);
  private readonly servicoNotificacao = inject(ServicoNotificacao);
  private readonly http = inject(HttpClient);

  protected readonly eventos = signal<EventoProjecao[]>(
    (this.rota.snapshot.data['eventos'] as EventoPesquisaRecurso).resultado.projecoes,
  );
  protected readonly rotulosCategoria = ROTULOS_CATEGORIA;
  protected readonly busca = signal('');
  protected readonly evento = signal('');
  protected readonly lotes = signal<LoteDisponivel[]>([]);
  protected readonly programacao = signal<Apresentacao[]>([]);
  protected readonly quantidades = signal<Record<string, number>>({});
  /** Autorizações de meia-entrada do usuário para o evento escolhido. */
  protected readonly solicitacoes = signal<Solicitacao[]>([]);
  protected readonly meiaAprovada = computed(() => {
    const agora = Date.now();
    return this.solicitacoes().find(
      s =>
        s.situacao === 'APROVADA' &&
        !!s.vencimento &&
        new Date(s.vencimento).getTime() > agora &&
        (!s.inicio || new Date(s.inicio).getTime() <= agora),
    );
  });
  protected readonly meiaEmAnalise = computed(() => this.solicitacoes().some(s => s.situacao === 'EM_ANALISE'));
  protected readonly usarMeia = signal(false);
  /** Categoria enviada na reserva: só a meia-entrada aprovada e escolhida pelo comprador. */
  protected readonly categoria = computed(() => (this.usarMeia() && this.meiaAprovada() ? MEIA_ENTRADA : ''));
  protected readonly enviando = signal(false);

  protected readonly selecoes = computed<Selecao[]>(() =>
    Object.entries(this.quantidades())
      .filter(([, quantidade]) => quantidade > 0)
      .map(([lote, quantidade]) => ({ lote, quantidade, categoria: this.categoria() || null })),
  );
  protected readonly totalIngressos = computed(() =>
    this.selecoes().reduce((soma, selecao) => soma + selecao.quantidade, 0),
  );
  protected readonly totalValor = computed(() => {
    const quantidades = this.quantidades();
    return this.lotes().reduce((soma, lote) => soma + this.precoUnitario(lote) * (quantidades[lote.identificador] ?? 0), 0);
  });
  protected readonly eventosFiltrados = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const agora = Date.now();
    return this.eventos().filter(e => new Date(e.termino).getTime() > agora && e.nome.toLowerCase().includes(termo));
  });
  protected readonly eventoSelecionado = computed(() => this.eventos().find(e => e.identificador === this.evento()));

  constructor() {
    const inicial = this.rota.snapshot.queryParamMap.get('evento');
    if (inicial) {
      this.selecionarEvento(inicial);
      this.usarMeia.set(this.rota.snapshot.queryParamMap.get('categoria') === MEIA_ENTRADA);
    }
  }

  protected selecionarEvento(evento: string) {
    this.evento.set(evento);
    this.usarMeia.set(false);
    this.solicitacoes.set([]);
    this.lotes.set([]);
    this.programacao.set([]);
    this.quantidades.set({});
    if (evento) {
      this.servico.lotes(evento).subscribe(lotes => this.lotes.set(lotes));
      programacaoPublicada(this.http, evento).subscribe(programacao => this.programacao.set(programacao));
      solicitacoesDoEvento(this.http, evento).subscribe(solicitacoes => this.solicitacoes.set(solicitacoes));
    }
  }

  /** Com a meia-entrada aprovada e escolhida, cada ingresso sai pela metade do preço do lote. */
  protected precoUnitario(lote: LoteDisponivel): number {
    return this.categoria() ? Math.round(lote.preco * 50) / 100 : lote.preco;
  }

  protected maximo(lote: LoteDisponivel): number {
    const limite = Math.min(lote.livres, MAXIMO_POR_LOTE);
    if (!this.categoria()) return limite;
    // A meia-entrada aprovada vale para um único ingresso na reserva inteira.
    const outros = Object.entries(this.quantidades())
      .filter(([identificador]) => identificador !== lote.identificador)
      .reduce((soma, [, quantidade]) => soma + quantidade, 0);
    return Math.min(limite, Math.max(0, 1 - outros));
  }

  protected alternarMeia(usar: boolean) {
    this.usarMeia.set(usar);
    if (usar && this.totalIngressos() > 1) {
      this.quantidades.set({});
    }
  }

  protected alterarQuantidade(lote: LoteDisponivel, valor: number) {
    const inteiro = Number.isFinite(valor) ? Math.floor(valor) : 0;
    const quantidade = Math.max(0, Math.min(this.maximo(lote), inteiro));
    this.quantidades.update(atual => ({ ...atual, [lote.identificador]: quantidade }));
  }

  protected podeComprar(lote: LoteDisponivel): boolean {
    return lote.vigente && !lote.esgotado;
  }

  protected reservar() {
    this.enviando.set(true);
    this.servico.reservar(this.selecoes()).subscribe({
      next: pedido => this.roteador.navigate(['/vendas/pedido', pedido.identificador, 'checkout']),
      error: () => {
        this.enviando.set(false);
        this.selecionarEvento(this.evento());
      },
    });
  }

  protected entrarNaFila(lote: LoteDisponivel) {
    this.servicoNotificacao.limparTodas();
    this.servicoFila.entrar(lote.identificador).subscribe(() => {
      this.servicoNotificacao.publicar('sucesso', `Você entrou na fila de espera do lote ${lote.nome}.`);
      this.roteador.navigate(['/vendas/fila-espera/pesquisa']);
    });
  }
}

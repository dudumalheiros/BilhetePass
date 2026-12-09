import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import {
  classeSeloFila,
  FilaEsperaPesquisaRecurso,
  FilaEsperaProjecao,
  ROTULOS_SITUACAO_FILA,
} from '../fila-espera';
import { ServicoFilaEspera } from '../servico-fila-espera';

@Component({
  selector: 'app-fila-espera-pesquisa',
  imports: [DatePipe, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoFilaEspera);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly rotulosSituacao = ROTULOS_SITUACAO_FILA;
  protected readonly classeSelo = classeSeloFila;
  protected readonly projecoes = signal<FilaEsperaProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly posicoes = signal<Record<string, number>>({});

  constructor() {
    this.aplicar(this.rota.snapshot.data['recurso'] as FilaEsperaPesquisaRecurso);
  }

  protected aceitar(entrada: FilaEsperaProjecao) {
    this.servico.aceitar(entrada.identificador).subscribe({
      next: pedido => {
        this.servicoNotificacao.publicar('sucesso', 'Oferta aceita. Finalize a compra em 15 minutos.');
        this.roteador.navigate(['/vendas/pedido', pedido.identificador, 'checkout']);
      },
      error: () => this.recarregar(),
    });
  }

  protected recusar(entrada: FilaEsperaProjecao) {
    this.servico.recusar(entrada.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', 'Oferta recusada. A vaga seguiu para o próximo da fila.');
        this.recarregar();
      },
      error: () => this.recarregar(),
    });
  }

  protected sair(entrada: FilaEsperaProjecao) {
    this.servico.sair(entrada.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', 'Você saiu da fila de espera.');
        this.recarregar();
      },
      error: () => this.recarregar(),
    });
  }

  private recarregar() {
    this.servico.pesquisa({}).subscribe(recurso => this.aplicar(recurso));
  }

  private aplicar(recurso: FilaEsperaPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
    for (const entrada of recurso.resultado.projecoes) {
      if (entrada.situacao === 'AGUARDANDO' || entrada.situacao === 'OFERTADA') {
        this.servico.posicao(entrada.identificador).subscribe(resposta =>
          this.posicoes.update(atual => ({ ...atual, [entrada.identificador]: resposta.posicao })),
        );
      }
    }
  }
}

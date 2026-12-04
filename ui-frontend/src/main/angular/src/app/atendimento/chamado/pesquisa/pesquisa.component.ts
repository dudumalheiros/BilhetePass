import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  ChamadoPesquisaRecurso,
  ChamadoProjecao,
  ROTULOS_SITUACAO,
  ROTULOS_TIPO,
  SITUACOES,
  SituacaoChamado,
  TIPOS,
  TipoChamado,
} from '../chamado';
import { ServicoChamado } from '../servico-chamado';
import { ServicoAutenticacao } from '../../../../d5';

@Component({
  selector: 'app-chamado-pesquisa',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ServicoChamado);
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);

  protected readonly tipos = TIPOS;
  protected readonly situacoes = SITUACOES;
  protected readonly rotulosTipo = ROTULOS_TIPO;
  protected readonly rotulosSituacao = ROTULOS_SITUACAO;
  protected readonly projecoes = signal<ChamadoProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly comprador = signal('');
  protected readonly tipo = signal<TipoChamado | ''>('');
  protected readonly situacao = signal<SituacaoChamado | ''>('');

  constructor() {
    const recurso = this.rota.snapshot.data['recurso'] as ChamadoPesquisaRecurso;
    this.aplicar(recurso);
    this.comprador.set(recurso.consulta.comprador ?? '');
    this.tipo.set(recurso.consulta.tipo ?? '');
    this.situacao.set(recurso.consulta.situacao ?? '');
  }

  protected pesquisar() {
    this.servico
      .pesquisa({ comprador: this.comprador(), tipo: this.tipo(), situacao: this.situacao() })
      .subscribe(recurso => this.aplicar(recurso));
  }

  protected classeSelo(situacao: SituacaoChamado): string {
    switch (situacao) {
      case 'ABERTO':
        return 'bp-selo-roxo';
      case 'EM_ANALISE':
        return 'bp-selo-ambar';
      default:
        return 'bp-selo-neutro';
    }
  }

  private aplicar(recurso: ChamadoPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
  }
}

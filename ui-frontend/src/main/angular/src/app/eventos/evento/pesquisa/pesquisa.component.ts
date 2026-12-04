import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ServicoAutenticacao, ServicoNotificacao } from '../../../../d5';
import { EventoAutorizacoes, EventoPesquisaRecurso, EventoProjecao, ROTULOS_SITUACAO, SITUACOES, SituacaoEvento } from '../evento';
import { ServicoEvento } from '../servico-evento';

@Component({
  selector: 'app-evento-pesquisa',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoEvento);
  private readonly servicoAutenticacao = inject(ServicoAutenticacao);

  protected readonly autorizacoes = computed(() =>
    this.servicoAutenticacao.autorizacoesDe<EventoAutorizacoes>('evento')
  );
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly situacoes = SITUACOES;
  protected readonly rotulos = ROTULOS_SITUACAO;
  protected readonly projecoes = signal<EventoProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly nome = signal('');
  protected readonly situacao = signal<SituacaoEvento | ''>('');
  protected readonly reagendando = signal<string | null>(null);
  protected readonly novoInicio = signal('');
  protected readonly novoTermino = signal('');

  constructor() {
    const recurso = this.rota.snapshot.data['recurso'] as EventoPesquisaRecurso;
    this.aplicar(recurso);
    this.nome.set(recurso.consulta.nome ?? '');
    this.situacao.set(recurso.consulta.situacao ?? '');
  }

  protected pesquisar() {
    this.servico
      .pesquisa({ nome: this.nome(), situacao: this.situacao() })
      .subscribe(recurso => this.aplicar(recurso));
  }

  protected publicar(identificador: string) {
    this.executar(this.servico.publicar(identificador), `Evento ${identificador} publicado.`);
  }

  protected cancelar(identificador: string) {
    this.executar(this.servico.cancelar(identificador), `Evento ${identificador} cancelado.`);
  }

  protected abrirReagendamento(identificador: string, inicio: string, termino: string) {
    this.reagendando.set(identificador);
    this.novoInicio.set(inicio);
    this.novoTermino.set(termino);
  }

  protected reagendamentoValido(): boolean {
    const inicio = this.novoInicio();
    const termino = this.novoTermino();
    return inicio !== '' && termino !== '' && termino >= inicio;
  }

  protected confirmarReagendamento() {
    const identificador = this.reagendando();
    if (!identificador) {
      return;
    }

    this.executar(
      this.servico.reagendar(identificador, this.novoInicio(), this.novoTermino()),
      `Evento ${identificador} reagendado.`
    );
    this.reagendando.set(null);
  }

  protected excluir(identificador: string) {
    this.roteador.navigate(['/eventos/evento', identificador, 'exclusao']);
  }

  private executar(operacao: ReturnType<ServicoEvento['publicar']>, mensagem: string) {
    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', mensagem);
        this.pesquisar();
      },
    });
  }

  protected classeSelo(situacao: SituacaoEvento): string {
    switch (situacao) {
      case 'PUBLICADO':
        return 'bp-selo-verde';
      case 'CANCELADO':
        return 'bp-selo-vermelho';
      default:
        return 'bp-selo-neutro';
    }
  }

  private aplicar(recurso: EventoPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
  }
}

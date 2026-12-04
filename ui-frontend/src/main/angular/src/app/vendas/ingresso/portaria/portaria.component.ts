import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { EventoPesquisaRecurso, EventoProjecao } from '../../../eventos/evento/evento';
import { classeSeloIngresso, IngressoProjecao, LeituraRecurso, ROTULOS_SITUACAO_INGRESSO } from '../ingresso';
import { ServicoIngresso } from '../servico-ingresso';

@Component({
  selector: 'app-portaria',
  imports: [DatePipe, FormsModule],
  templateUrl: './portaria.component.html',
  styleUrl: './portaria.component.scss',
})
export class PortariaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ServicoIngresso);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly rotulos = ROTULOS_SITUACAO_INGRESSO;
  protected readonly classeSelo = classeSeloIngresso;
  protected readonly eventos = signal<EventoProjecao[]>(
    (this.rota.snapshot.data['eventos'] as EventoPesquisaRecurso).resultado.projecoes,
  );
  protected readonly evento = signal('');
  protected readonly participantes = signal<IngressoProjecao[]>([]);
  protected readonly codigo = signal('');
  protected readonly codigoReversao = signal('');
  protected readonly confirmado = signal(false);
  protected readonly ultimaLeitura = signal<LeituraRecurso | null>(null);

  protected readonly utilizados = computed(() => this.participantes().filter(p => p.situacao === 'UTILIZADO').length);
  protected readonly validos = computed(() => this.participantes().filter(p => p.situacao === 'VALIDO').length);

  protected selecionarEvento(evento: string) {
    this.evento.set(evento);
    this.participantes.set([]);
    this.ultimaLeitura.set(null);
    this.recarregar();
  }

  protected registrar() {
    this.ultimaLeitura.set(null);
    this.servico.registrarCheckin(this.codigo().trim()).subscribe({
      next: leitura => {
        this.ultimaLeitura.set(leitura);
        this.servicoNotificacao.publicar('sucesso', `Entrada liberada: ${leitura.titular}.`);
        this.codigo.set('');
        this.recarregar();
      },
    });
  }

  protected reverter() {
    this.servico.reverterCheckin(this.codigoReversao().trim(), this.confirmado()).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', 'Check-in revertido. O ingresso voltou a ficar válido.');
        this.codigoReversao.set('');
        this.confirmado.set(false);
        this.ultimaLeitura.set(null);
        this.recarregar();
      },
    });
  }

  private recarregar() {
    if (this.evento()) {
      this.servico.participantes(this.evento()).subscribe(lista => this.participantes.set(lista));
    }
  }
}

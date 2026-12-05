import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { Evento, EventoRecurso, LocalProjecao, ROTULOS_SITUACAO } from '../evento';
import { FormularioComponent } from '../formulario/formulario.component';
import { ServicoEvento } from '../servico-evento';

@Component({
  selector: 'app-evento-alteracao',
  imports: [DatePipe, FormularioComponent, RouterLink],
  templateUrl: './alteracao.component.html',
  styleUrl: './alteracao.component.scss',
})
export class AlteracaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoEvento);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  private readonly recurso = this.rota.snapshot.data['recurso'] as EventoRecurso;
  protected readonly rotulos = ROTULOS_SITUACAO;
  protected readonly evento = this.recurso.agregado;
  protected readonly autorizacoes = this.recurso.autorizacoes;
  protected readonly locais = this.rota.snapshot.data['locais'] as LocalProjecao[];

  protected alterar(evento: Evento) {
    this.servico.alterar(evento).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Evento ${evento.nome} alterado.`);
        this.voltar();
      },
    });
  }

  protected publicar() {
    this.servico.publicar(this.evento.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Evento ${this.evento.nome} publicado.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/eventos/evento/pesquisa']);
  }
}

import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { Evento, EventoRecurso } from '../evento';
import { FormularioComponent } from '../formulario/formulario.component';
import { ServicoEvento } from '../servico-evento';

@Component({
  selector: 'app-evento-alteracao',
  imports: [FormularioComponent],
  templateUrl: './alteracao.component.html',
  styleUrl: './alteracao.component.scss',
})
export class AlteracaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoEvento);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  private readonly recurso = this.rota.snapshot.data['recurso'] as EventoRecurso;
  protected readonly evento = this.recurso.agregado;
  protected readonly autorizacoes = this.recurso.autorizacoes;

  protected alterar(evento: Evento) {
    this.servico.alterar(evento).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Evento ${evento.identificador} alterado.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/eventos/evento/pesquisa']);
  }
}

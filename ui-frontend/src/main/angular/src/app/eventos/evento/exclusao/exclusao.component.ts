import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { EventoRecurso } from '../evento';
import { ServicoEvento } from '../servico-evento';

@Component({
  selector: 'app-evento-exclusao',
  imports: [],
  templateUrl: './exclusao.component.html',
  styleUrl: './exclusao.component.scss',
})
export class ExclusaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoEvento);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  private readonly recurso = this.rota.snapshot.data['recurso'] as EventoRecurso;
  protected readonly evento = this.recurso.agregado;
  protected readonly autorizacoes = this.recurso.autorizacoes;

  protected excluir() {
    this.servico.excluir(this.evento.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Evento ${this.evento.identificador} excluído.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/eventos/evento/pesquisa']);
  }
}

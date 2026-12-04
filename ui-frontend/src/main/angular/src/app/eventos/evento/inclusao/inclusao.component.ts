import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { Evento, eventoVazio, LocalProjecao } from '../evento';
import { FormularioComponent } from '../formulario/formulario.component';
import { ServicoEvento } from '../servico-evento';

@Component({
  selector: 'app-evento-inclusao',
  imports: [FormularioComponent],
  templateUrl: './inclusao.component.html',
  styleUrl: './inclusao.component.scss',
})
export class InclusaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoEvento);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly evento = eventoVazio();
  protected readonly locais = this.rota.snapshot.data['locais'] as LocalProjecao[];

  protected incluir(evento: Evento) {
    this.servico.incluir(evento).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Rascunho de ${evento.nome} salvo.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/eventos/evento/pesquisa']);
  }
}

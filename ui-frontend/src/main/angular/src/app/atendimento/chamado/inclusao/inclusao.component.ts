import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { ROTULOS_TIPO, TIPOS, TipoChamado } from '../chamado';
import { ServicoChamado } from '../servico-chamado';

@Component({
  selector: 'app-chamado-inclusao',
  imports: [FormsModule],
  templateUrl: './inclusao.component.html',
  styleUrl: './inclusao.component.scss',
})
export class InclusaoComponent {
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoChamado);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly tipos = TIPOS;
  protected readonly rotulosTipo = ROTULOS_TIPO;
  protected readonly identificador = signal('');
  protected readonly pedido = signal('');
  protected readonly tipo = signal<TipoChamado>('DUVIDA');
  protected readonly texto = signal('');

  protected abrir() {
    this.servico.abrir(this.identificador(), this.pedido(), this.tipo(), this.texto()).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Chamado ${this.identificador()} aberto.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/atendimento/chamado/pesquisa']);
  }
}

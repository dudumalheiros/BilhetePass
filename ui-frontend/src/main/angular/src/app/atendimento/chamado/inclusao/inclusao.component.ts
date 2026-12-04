import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import {
  MOTIVOS,
  MotivoReembolso,
  ROTULOS_MOTIVO,
  ROTULOS_TIPO,
  TIPOS,
  TipoChamado,
} from '../chamado';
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
  protected readonly assunto = signal('');
  protected readonly motivo = signal<MotivoReembolso>('IMPOSSIBILIDADE_DE_COMPARECIMENTO');
  protected readonly texto = signal('');
  protected readonly motivos = MOTIVOS;
  protected readonly rotulosMotivo = ROTULOS_MOTIVO;

  protected trocarTipo(tipo: TipoChamado) {
    this.tipo.set(tipo);
  }

  protected abrir() {
    const motivo = this.tipo() === 'REEMBOLSO' ? this.motivo() : null;

    this.servico
      .abrir(this.identificador(), this.pedido(), this.assunto(), this.tipo(), motivo, this.texto())
      .subscribe({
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

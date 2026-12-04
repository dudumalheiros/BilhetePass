import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { ServicoNotificacao } from '../../../../d5';
import { Chamado, ChamadoRecurso, ROTULOS_SITUACAO, ROTULOS_MOTIVO, ROTULOS_TIPO } from '../chamado';
import { ServicoChamado } from '../servico-chamado';

@Component({
  selector: 'app-chamado-visualizacao',
  imports: [DatePipe, FormsModule],
  templateUrl: './visualizacao.component.html',
  styleUrl: './visualizacao.component.scss',
})
export class VisualizacaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoChamado);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly rotulosTipo = ROTULOS_TIPO;
  protected readonly rotulosMotivo = ROTULOS_MOTIVO;
  protected readonly rotulosSituacao = ROTULOS_SITUACAO;
  protected readonly chamado = signal<Chamado>((this.rota.snapshot.data['recurso'] as ChamadoRecurso).agregado);
  protected readonly autorizacoes = (this.rota.snapshot.data['recurso'] as ChamadoRecurso).autorizacoes;
  protected readonly texto = signal('');

  protected responder() {
    this.executar(this.servico.responder(this.chamado().identificador, this.texto()), 'Resposta registrada.');
  }

  protected encerrar() {
    this.executar(this.servico.encerrar(this.chamado().identificador, this.texto()), 'Chamado encerrado.');
  }

  protected aprovar() {
    this.executar(this.servico.aprovarReembolso(this.chamado().identificador), 'Reembolso aprovado e estornado.');
  }

  protected recusar() {
    this.executar(this.servico.recusarReembolso(this.chamado().identificador, this.texto()), 'Reembolso recusado.');
  }

  protected classeSelo(): string {
    switch (this.chamado().situacao) {
      case 'ABERTO':
        return 'bp-selo-roxo';
      case 'EM_ANALISE':
        return 'bp-selo-ambar';
      default:
        return 'bp-selo-neutro';
    }
  }

  protected voltar() {
    this.roteador.navigate(['/atendimento/chamado/pesquisa']);
  }

  private executar(operacao: Observable<void>, mensagem: string) {
    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', mensagem);
        this.texto.set('');
        this.recarregar();
      },
    });
  }

  private recarregar() {
    this.servico
      .visualizacao(this.chamado().identificador)
      .subscribe(recurso => this.chamado.set(recurso.agregado));
  }
}

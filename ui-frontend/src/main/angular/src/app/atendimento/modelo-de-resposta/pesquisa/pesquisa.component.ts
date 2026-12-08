import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { TipoChamado } from '../../chamado/chamado';
import {
  ModeloDeRespostaPesquisaRecurso,
  ModeloDeRespostaProjecao,
  ROTULOS_TIPO,
  TIPOS,
} from '../modelo-de-resposta';
import { ServicoModeloDeResposta } from '../servico-modelo-de-resposta';

@Component({
  selector: 'app-modelo-de-resposta-pesquisa',
  imports: [FormsModule, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ServicoModeloDeResposta);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly tipos = TIPOS;
  protected readonly rotulosTipo = ROTULOS_TIPO;
  protected readonly projecoes = signal<ModeloDeRespostaProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly titulo = signal('');
  protected readonly tipo = signal<TipoChamado | ''>('');
  protected readonly ativo = signal('');

  constructor() {
    this.aplicar(this.rota.snapshot.data['recurso'] as ModeloDeRespostaPesquisaRecurso);
  }

  protected pesquisar() {
    this.servico
      .pesquisa({ titulo: this.titulo(), tipo: this.tipo(), ativo: this.ativo() })
      .subscribe(recurso => this.aplicar(recurso));
  }

  protected alternarSituacao(projecao: ModeloDeRespostaProjecao) {
    const ativo = !projecao.ativo;
    this.servico.alterar({ ...projecao, ativo }).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Modelo ${projecao.titulo} ${ativo ? 'reativado' : 'desativado'}.`);
        this.pesquisar();
      },
    });
  }

  protected excluir(projecao: ModeloDeRespostaProjecao) {
    if (!confirm(`Excluir o modelo "${projecao.titulo}"?`)) {
      return;
    }
    this.servico.excluir(projecao.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Modelo ${projecao.titulo} excluído.`);
        this.pesquisar();
      },
    });
  }

  private aplicar(recurso: ModeloDeRespostaPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
  }
}

import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import {
  COTAS,
  CotaPatrocinio,
  formatarCnpj,
  PatrocinadorPesquisaRecurso,
  PatrocinadorProjecao,
  ROTULOS_COTA,
} from '../patrocinador';
import { ServicoPatrocinador } from '../servico-patrocinador';

@Component({
  selector: 'app-patrocinador-pesquisa',
  imports: [FormsModule, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: './pesquisa.component.scss',
})
export class PesquisaComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ServicoPatrocinador);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly cotas = COTAS;
  protected readonly rotulosCota = ROTULOS_COTA;
  protected readonly formatarCnpj = formatarCnpj;
  protected readonly projecoes = signal<PatrocinadorProjecao[]>([]);
  protected readonly total = signal(0);
  protected readonly nome = signal('');
  protected readonly cota = signal<CotaPatrocinio | ''>('');
  protected readonly ativo = signal('');

  constructor() {
    this.aplicar(this.rota.snapshot.data['recurso'] as PatrocinadorPesquisaRecurso);
  }

  protected pesquisar() {
    this.servico
      .pesquisa({ nome: this.nome(), cota: this.cota(), ativo: this.ativo() })
      .subscribe(recurso => this.aplicar(recurso));
  }

  protected classeCota(cota: CotaPatrocinio): string {
    switch (cota) {
      case 'OURO':
        return 'bp-selo-ambar';
      case 'PRATA':
        return 'bp-selo-roxo';
      default:
        return 'bp-selo-neutro';
    }
  }

  protected alternarSituacao(projecao: PatrocinadorProjecao) {
    const ativo = !projecao.ativo;
    this.servico.alterar({ ...projecao, ativo }).subscribe({
      next: () => {
        this.servicoNotificacao.publicar(
          'sucesso',
          `Patrocinador ${projecao.nomeFantasia} ${ativo ? 'reativado' : 'desativado'}.`,
        );
        this.pesquisar();
      },
    });
  }

  protected excluir(projecao: PatrocinadorProjecao) {
    if (!confirm(`Excluir o patrocinador "${projecao.nomeFantasia}"?`)) {
      return;
    }
    this.servico.excluir(projecao.identificador).subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Patrocinador ${projecao.nomeFantasia} excluído.`);
        this.pesquisar();
      },
    });
  }

  private aplicar(recurso: PatrocinadorPesquisaRecurso) {
    this.projecoes.set(recurso.resultado.projecoes);
    this.total.set(recurso.resultado.total);
  }
}

import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { COTAS, CotaPatrocinio, formatarCnpj, PatrocinadorRecurso, patrocinadorVazio, ROTULOS_COTA } from '../patrocinador';
import { ServicoPatrocinador } from '../servico-patrocinador';

@Component({
  selector: 'app-patrocinador-edicao',
  imports: [FormsModule],
  templateUrl: './edicao.component.html',
  styleUrl: './edicao.component.scss',
})
export class EdicaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoPatrocinador);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  private readonly original =
    (this.rota.snapshot.data['recurso'] as PatrocinadorRecurso | undefined)?.agregado ?? patrocinadorVazio();

  protected readonly cotas = COTAS;
  protected readonly rotulosCota = ROTULOS_COTA;
  protected readonly inclusao = this.original.identificador === null;
  protected readonly ativo = this.original.ativo;
  protected readonly razaoSocial = signal(this.original.razaoSocial);
  protected readonly nomeFantasia = signal(this.original.nomeFantasia);
  protected readonly cnpj = signal(formatarCnpj(this.original.cnpj));
  protected readonly cota = signal<CotaPatrocinio>(this.original.cota);
  protected readonly site = signal(this.original.site ?? '');

  protected digitosCnpj(): number {
    return this.cnpj().replace(/\D/g, '').length;
  }

  protected salvar() {
    const patrocinador = {
      ...this.original,
      razaoSocial: this.razaoSocial(),
      nomeFantasia: this.nomeFantasia(),
      cnpj: this.cnpj().replace(/\D/g, ''),
      cota: this.cota(),
      site: this.site().trim() || null,
    };
    const operacao = this.inclusao ? this.servico.incluir(patrocinador) : this.servico.alterar(patrocinador);

    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar(
          'sucesso',
          `Patrocinador ${patrocinador.nomeFantasia} ${this.inclusao ? 'incluído' : 'alterado'}.`,
        );
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/eventos/patrocinador/pesquisa']);
  }
}

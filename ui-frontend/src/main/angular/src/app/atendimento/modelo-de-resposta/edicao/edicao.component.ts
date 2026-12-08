import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ServicoNotificacao } from '../../../../d5';
import { TipoChamado } from '../../chamado/chamado';
import {
  modeloVazio,
  ModeloDeRespostaRecurso,
  ROTULOS_TIPO,
  TAMANHO_TEXTO,
  TAMANHO_TITULO,
  TIPOS,
} from '../modelo-de-resposta';
import { ServicoModeloDeResposta } from '../servico-modelo-de-resposta';

@Component({
  selector: 'app-modelo-de-resposta-edicao',
  imports: [FormsModule],
  templateUrl: './edicao.component.html',
  styleUrl: './edicao.component.scss',
})
export class EdicaoComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoModeloDeResposta);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  private readonly original =
    (this.rota.snapshot.data['recurso'] as ModeloDeRespostaRecurso | undefined)?.agregado ?? modeloVazio();

  protected readonly tipos = TIPOS;
  protected readonly rotulosTipo = ROTULOS_TIPO;
  protected readonly tamanhoTitulo = TAMANHO_TITULO;
  protected readonly tamanhoTexto = TAMANHO_TEXTO;
  protected readonly inclusao = this.original.identificador === null;
  protected readonly ativo = this.original.ativo;
  protected readonly titulo = signal(this.original.titulo);
  protected readonly tipo = signal<TipoChamado>(this.original.tipo);
  protected readonly texto = signal(this.original.texto);

  protected salvar() {
    const modelo = { ...this.original, titulo: this.titulo(), tipo: this.tipo(), texto: this.texto() };
    const operacao = this.inclusao ? this.servico.incluir(modelo) : this.servico.alterar(modelo);

    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', `Modelo ${modelo.titulo} ${this.inclusao ? 'incluído' : 'alterado'}.`);
        this.voltar();
      },
    });
  }

  protected voltar() {
    this.roteador.navigate(['/atendimento/modelo-de-resposta/pesquisa']);
  }
}

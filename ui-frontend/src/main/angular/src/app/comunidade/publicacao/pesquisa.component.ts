import { Component, effect, inject, linkedSignal, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ServicoAutenticacao } from '../../../d5';
import { PUB, DEN, AvaliacaoOculta, Conversa, Post } from '../../compartilhado/consultas';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';
@Component({
  selector: 'app-comunidade',
  imports: [FormsModule, DecimalPipe, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<Conversa> {
  auth = inject(ServicoAutenticacao);
  filtro = linkedSignal(() => this.dados().evento);
  /** Avaliações ocultadas no evento, visíveis apenas para a equipe, que pode restaurá-las. */
  readonly ocultas = signal<AvaliacaoOculta[]>([]);
  restaurando: string | null = null;
  motivoRestauracao = '';
  constructor() {
    super();
    effect(() => {
      const d = this.dados();
      this.ocultas.set([]);
      if (d.evento && d.permissoes.equipe) {
        this.http
          .get<AvaliacaoOculta[]>(PUB + '/evento/' + idUrl(d.evento) + '/avaliacoes-ocultas')
          .subscribe({ next: (lista) => this.ocultas.set(lista), error: () => this.ocultas.set([]) });
      }
    });
  }
  restaurar(avaliacao: AvaliacaoOculta) {
    return this.enviar(
      PUB + '/' + idUrl(avaliacao.identificador) + '/restaurar-avaliacao',
      { motivo: this.motivoRestauracao.trim() },
      'Avaliação restaurada.',
      () => {
        this.restaurando = null;
        this.motivoRestauracao = '';
      },
    );
  }
  texto = '';
  tipo = 'perguntar';
  nota = 5;
  comentario = '';
  alvo: Post | null = null;
  acao = '';
  resposta = '';
  oficial = false;
  get retorno() {
    return this.router.url;
  }
  filtrar() {
    if (!this.dados().eventos.some((e) => e.identificador === this.filtro())) return;
    this.fechar();
    this.texto = '';
    this.comentario = '';
    return this.router.navigate([], {
      relativeTo: this.rota,
      queryParams: { evento: this.filtro() },
    });
  }
  private get url() {
    return PUB + '/evento/' + idUrl(this.dados().evento);
  }
  publicar() {
    return this.enviar(
      this.url + '/' + this.tipo,
      { texto: this.texto.trim() },
      'Publicação enviada.',
      () => (this.texto = ''),
    );
  }
  async apagar(pergunta: Post): Promise<void> {
    if (window.confirm('Apagar esta pergunta da comunidade?')) {
      await this.enviar(PUB + '/' + idUrl(pergunta.identificador) + '/apagar', {}, 'Pergunta apagada.', () => this.fechar());
    }
  }
  avaliar() {
    const minha = this.dados().minha;
    return this.enviar(
      minha ? PUB + '/' + idUrl(minha.identificador) + '/revisar-avaliacao' : this.url + '/avaliar',
      { nota: this.nota, comentario: this.comentario.trim() },
      'Avaliação salva.',
      () => (this.comentario = ''),
    );
  }
  editarNota() {
    const a = this.dados().minha;
    if (a) {
      this.nota = a.nota;
      this.comentario = a.comentario;
    }
  }
  abrir(p: Post, acao: string) {
    this.alvo = p;
    this.acao = acao;
    this.resposta = acao === 'editar' ? p.texto : '';
    this.oficial = false;
  }
  fechar() {
    this.alvo = null;
    this.acao = '';
    this.resposta = '';
  }
  confirmar() {
    if (!this.alvo) return;
    const id = this.alvo.identificador,
      denuncia = this.acao === 'denunciar';
    if (this.acao === 'ocultar') {
      return this.enviar(
        PUB + '/' + idUrl(id) + '/ocultar-avaliacao',
        { motivo: this.resposta.trim() },
        'Avaliação ocultada.',
        () => this.fechar(),
      );
    }
    const url = denuncia ? DEN + '/denunciar' : PUB + '/' + idUrl(id) + '/' + this.acao;
    const body = denuncia
      ? { publicacao: id, motivo: this.resposta.trim() }
      : this.acao === 'editar'
        ? { texto: this.resposta.trim() }
        : { texto: this.resposta.trim(), oficial: this.oficial };
    return this.enviar(
      url,
      body,
      denuncia ? 'Denúncia enviada para análise.' : 'Publicação salva.',
      () => this.fechar(),
    );
  }
}

import { Component, inject, linkedSignal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ServicoAutenticacao } from '../../../d5';
import { PUB, DEN, Conversa, Post } from '../../compartilhado/consultas';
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

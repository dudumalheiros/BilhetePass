import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { ServicoAutenticacao } from '../../../d5';
import {
  COMUNICADO,
  Comunicado,
  DetalheComunicado,
  PaginaComunicacao,
  SEGUIMENTO,
} from '../../compartilhado/consultas-novos-subdominios';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';

@Component({
  selector: 'app-comunicados',
  imports: [FormsModule, DatePipe],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<PaginaComunicacao> {
  private readonly auth = inject(ServicoAutenticacao);
  readonly detalhe = signal<DetalheComunicado | null>(null);
  aberto = '';
  audiencia: 'lote' | 'seguidores' = 'lote';
  evento = '';
  lote = '';
  assunto = '';
  texto = '';
  opcoes = '';

  get podeEnviar() {
    return this.auth.autorizacoesDe('comunicado')?.incluir === true;
  }

  async ver(c: Comunicado) {
    this.aberto = c.identificador;
    this.detalhe.set(
      await firstValueFrom(
        this.http.get<DetalheComunicado>(COMUNICADO + '/' + idUrl(c.identificador) + '/detalhe'),
      ),
    );
  }

  enviarComunicado() {
    const opcoes = this.opcoes
      .split('\n')
      .map((o) => o.trim())
      .filter((o) => o);
    const base = { evento: this.evento.trim(), assunto: this.assunto.trim(), texto: this.texto.trim(), opcoes };
    const lote = this.audiencia === 'lote';
    return this.enviar(
      COMUNICADO + (lote ? '/enviar-por-lote' : '/enviar-aos-seguidores'),
      lote ? { ...base, lote: this.lote.trim() } : base,
      'Comunicado enviado.',
      () => {
        this.assunto = '';
        this.texto = '';
        this.opcoes = '';
      },
    );
  }

  votar(indice: number) {
    return this.enviar(COMUNICADO + '/' + idUrl(this.aberto) + '/votar', { opcao: indice }, 'Voto registrado.', () =>
      this.detalhe.set(null),
    );
  }

  seguir(organizador: string, seguindo: boolean) {
    return this.enviar(
      SEGUIMENTO + (seguindo ? '/deixar-de-seguir' : '/seguir'),
      { organizador },
      seguindo ? 'Você deixou de seguir ' + organizador + '.' : 'Agora você segue ' + organizador + '.',
    );
  }
}

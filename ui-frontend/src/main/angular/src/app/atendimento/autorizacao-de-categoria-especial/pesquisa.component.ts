import { ServicoAutenticacao } from '../../../d5';
import { Component, computed, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AUT, MEIA_ENTRADA, Solicitacao } from '../../compartilhado/consultas';
import { PaginaOperacao, Pesquisa } from '../../compartilhado/pagina-operacao';
import { Conversa } from '../../compartilhado/consultas';
@Component({
  selector: 'app-solicitacoes',
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<Pesquisa<Solicitacao>> {
  private readonly auth = inject(ServicoAutenticacao);
  readonly podeSolicitar = computed(() => this.auth.autorizacoesDe('evento')?.incluir === false);
  eventos = this.rota.snapshot.data['eventos'] as Conversa['eventos'];
  evento = this.eventos.find(e => e.identificador === this.rota.snapshot.queryParamMap.get('evento'))?.identificador ?? '';
  readonly categoria = MEIA_ENTRADA;
  comprovante = '';
  solicitar() {
    if (!this.podeSolicitar() || !this.eventos.some(e => e.identificador === this.evento)) return;
    return this.enviar(
      AUT + '/solicitar',
      {
        evento: this.evento.trim(),
        categoria: this.categoria,
        comprovante: this.comprovante.trim(),
      },
      'Solicitação enviada para análise.',
      () => (this.comprovante = ''),
    );
  }
}

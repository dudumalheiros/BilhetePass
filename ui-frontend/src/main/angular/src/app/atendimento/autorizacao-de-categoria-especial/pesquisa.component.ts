import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AUT, Solicitacao } from '../../compartilhado/consultas';
import { PaginaOperacao, Pesquisa } from '../../compartilhado/pagina-operacao';
import { Conversa } from '../../compartilhado/consultas';
@Component({
  selector: 'app-solicitacoes',
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<Pesquisa<Solicitacao>> {
  eventos = this.rota.snapshot.data['eventos'] as Conversa['eventos'];
  evento = this.eventos.find(e => e.identificador === this.rota.snapshot.queryParamMap.get('evento'))?.identificador ?? '';
  categoria = '';
  comprovante = '';
  solicitar() {
    if (!this.eventos.some(e => e.identificador === this.evento)) return;
    return this.enviar(
      AUT + '/solicitar',
      {
        evento: this.evento.trim(),
        categoria: this.categoria.trim(),
        comprovante: this.comprovante.trim(),
      },
      'Solicitação enviada para análise.',
      () => (this.comprovante = ''),
    );
  }
}

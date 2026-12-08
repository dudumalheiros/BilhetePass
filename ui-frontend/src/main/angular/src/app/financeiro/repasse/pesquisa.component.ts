import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ServicoAutenticacao } from '../../../d5';
import { PaginaRepasse, REPASSE } from '../../compartilhado/consultas-novos-subdominios';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';

@Component({
  selector: 'app-repasses',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<PaginaRepasse> {
  private readonly auth = inject(ServicoAutenticacao);
  chavePix = '';
  motivo = '';
  recusando = '';

  get administrador() {
    return this.auth.autorizacoesDe('repasse')?.alterar === true;
  }

  solicitar(evento: string) {
    return this.enviar(REPASSE + '/solicitar', { evento, chavePix: this.chavePix.trim() }, 'Repasse solicitado.');
  }

  pagar(id: string) {
    return this.enviar(REPASSE + '/' + idUrl(id) + '/pagar', {}, 'Repasse pago pelo gateway simulado.');
  }

  recusar(id: string) {
    return this.enviar(REPASSE + '/' + idUrl(id) + '/recusar', { motivo: this.motivo.trim() }, 'Repasse recusado.', () => {
      this.motivo = '';
      this.recusando = '';
    });
  }
}

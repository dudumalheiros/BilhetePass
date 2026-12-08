import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, DecimalPipe } from '@angular/common';
import { LOCACAO, PaginaLocacao } from '../../compartilhado/consultas-novos-subdominios';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';

@Component({
  selector: 'app-locacoes',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<PaginaLocacao> {
  espaco = '';
  finalidade = '';
  publico = 100;
  inicio = '';
  fim = '';
  forma = 'PIX';

  nomeDoEspaco(codigo: string) {
    return this.dados().espacos.find((e) => e.codigo === codigo)?.nome ?? codigo;
  }

  solicitar() {
    return this.enviar(
      LOCACAO + '/solicitar',
      { espaco: this.espaco, finalidade: this.finalidade.trim(), publico: this.publico, inicio: this.inicio, fim: this.fim },
      'Locação solicitada. Pague em até 30 minutos para confirmar.',
      () => (this.finalidade = ''),
    );
  }

  pagar(id: string) {
    return this.enviar(LOCACAO + '/' + idUrl(id) + '/pagar', { forma: this.forma }, 'Pagamento aprovado pelo gateway simulado.');
  }

  cancelar(id: string) {
    return this.enviar(LOCACAO + '/' + idUrl(id) + '/cancelar', {}, 'Locação cancelada.');
  }
}

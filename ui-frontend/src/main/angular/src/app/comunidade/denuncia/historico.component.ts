import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { DEN, DetalheDenuncia } from '../../compartilhado/consultas';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';
@Component({
  selector: 'app-historico-denuncia',
  imports: [FormsModule, RouterLink, DatePipe],
  templateUrl: './historico.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class HistoricoComponent extends PaginaOperacao<DetalheDenuncia> {
  motivo = '';
  acao = 'MANTER';
  decidir() {
    const d = this.dados().detalhe.agregado;
    return this.enviar(
      DEN + '/' + idUrl(d.identificador) + '/decidir',
      { acao: d.decisao === 'OCULTAR' ? 'RESTAURAR' : this.acao, motivo: this.motivo.trim() },
      'Decisão registrada.',
      () => (this.motivo = ''),
    );
  }
}

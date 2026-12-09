import { ServicoAutenticacao } from '../../../d5';
import { PedidoAutorizacoes } from '../../vendas/pedido/pedido';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AUT, DetalheAut } from '../../compartilhado/consultas';
import { PaginaOperacao, idUrl } from '../../compartilhado/pagina-operacao';
@Component({
  selector: 'app-analise',
  imports: [FormsModule, RouterLink, DatePipe],
  templateUrl: './analise.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class AnaliseComponent extends PaginaOperacao<{
  detalhe: DetalheAut;
  permissoes: { equipe: boolean };
}> {
  protected readonly auth = inject(ServicoAutenticacao);
  protected podeReservar(comprador: string) {
    return comprador === this.auth.usuarioAtual() &&
      this.auth.autorizacoesDe<PedidoAutorizacoes>('pedido')?.reservar === true;
  }
  motivo = '';
  private get url() {
    return AUT + '/' + idUrl(this.dados().detalhe.agregado.identificador);
  }
  aprovar() {
    return this.enviar(
      this.url + '/aprovar',
      {},
      'Autorização aprovada.',
    );
  }
  recusar() {
    return this.enviar(this.url + '/recusar', { motivo: this.motivo.trim() }, 'Recusa registrada.');
  }
}

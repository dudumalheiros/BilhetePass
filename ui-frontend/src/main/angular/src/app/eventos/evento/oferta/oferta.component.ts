import { Component } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Tipo, Oferta, LoteOferta, Campanha, ofertaUrl } from '../../../compartilhado/consultas';
import { PaginaOperacao, idUrl } from '../../../compartilhado/pagina-operacao';
@Component({
  selector: 'app-oferta',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink],
  templateUrl: './oferta.component.html',
  styleUrl: '../../../compartilhado/operacoes.scss',
})
export class OfertaComponent extends PaginaOperacao<Oferta> {
  secoes = ['Tipos', 'Lotes', 'Campanhas', 'Cortesias'];
  secao = 'Lotes';
  tipo = { codigo: '', nome: '' };
  editandoTipo = false;
  lote = this.loteVazio();
  editandoLote = false;
  campanha = this.campanhaVazia();
  editandoCampanha = false;
  origem = '';
  destino = '';
  vagas = 1;
  cota = this.dados().cotaCortesias;
  titular = '';
  private loteVazio() {
    return {
      identificador: '',
      nome: '',
      codigoTipo: this.dados().tipos[0]?.codigo ?? '',
      quantidade: 0,
      preco: { valor: 0 },
      vigencia: { inicio: '', fim: '' },
    };
  }
  private campanhaVazia() {
    return { codigo: '', tipo: 'PERCENTUAL', valor: 10, limite: 1, inicio: '', fim: '' };
  }
  private acao(path: string, body: unknown, msg: string, ok?: () => void) {
    return this.enviar(ofertaUrl(this.dados().identificador) + '/' + path, body, msg, ok);
  }
  novoTipo() {
    this.tipo = { codigo: '', nome: '' };
    this.editandoTipo = false;
  }
  editarTipo(t: Tipo) {
    this.tipo = { ...t };
    this.editandoTipo = true;
  }
  salvarTipo() {
    return this.acao(
      'tipos/' + (this.editandoTipo ? 'alterar' : 'cadastrar'),
      this.tipo,
      'Tipo salvo.',
      () => this.novoTipo(),
    );
  }
  novoLote() {
    this.lote = this.loteVazio();
    this.editandoLote = false;
  }
  editarLote(l: LoteOferta) {
    this.lote = structuredClone(l);
    this.editandoLote = true;
  }
  salvarLote() {
    return this.acao(
      'lotes/' + (this.editandoLote ? 'alterar' : 'cadastrar'),
      this.lote,
      'Lote salvo.',
      () => this.novoLote(),
    );
  }
  remover(grupo: 'tipos' | 'lotes', codigo: string) {
    if (confirm('Excluir ' + codigo + '?'))
      return this.acao(grupo + '/' + idUrl(codigo) + '/excluir', {}, 'Exclusão concluída.', () =>
        grupo === 'tipos' ? this.novoTipo() : this.novoLote(),
      );
    return;
  }
  encerrar(id: string) {
    if (confirm('Encerrar as vendas deste lote?'))
      return this.acao('lotes/' + idUrl(id) + '/encerrar', {}, 'Lote encerrado.');
    return;
  }
  redistribuir() {
    return this.acao(
      'lotes/redistribuir',
      { origem: this.origem, destino: this.destino, quantidade: this.vagas },
      'Vagas redistribuídas.',
    );
  }
  novaCampanha() {
    this.campanha = this.campanhaVazia();
    this.editandoCampanha = false;
  }
  editarCampanha(c: Campanha) {
    this.campanha = {
      codigo: c.identificador,
      tipo: c.tipoDesconto,
      valor: c.valorDesconto?.valor ?? c.percentualDesconto ?? 0,
      limite: c.limiteDeUsos,
      inicio: c.vigencia.inicio,
      fim: c.vigencia.fim,
    };
    this.editandoCampanha = true;
  }
  salvarCampanha() {
    const c = this.campanha;
    return this.acao(
      'campanhas/' + (this.editandoCampanha ? 'alterar' : 'cadastrar'),
      {
        codigo: c.codigo,
        tipoDesconto: c.tipo,
        valorDesconto: c.tipo === 'VALOR' ? { valor: c.valor } : null,
        percentualDesconto: c.tipo === 'PERCENTUAL' ? c.valor : null,
        limiteDeUsos: c.limite,
        vigencia: { inicio: c.inicio, fim: c.fim },
      },
      'Campanha salva.',
      () => this.novaCampanha(),
    );
  }
  desativar(id: string) {
    if (confirm('Desativar a campanha ' + id + '?'))
      return this.acao('campanhas/' + idUrl(id) + '/desativar', {}, 'Campanha desativada.');
    return;
  }
  definirCota() {
    return this.acao('cortesias/cota', { quantidade: this.cota }, 'Cota atualizada.');
  }
  emitir() {
    return this.acao(
      'cortesias/emitir',
      { titular: this.titular.trim() },
      'Cortesia emitida.',
      () => (this.titular = ''),
    );
  }
}

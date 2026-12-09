import { Component, signal } from '@angular/core';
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
  /** Logins cadastrados, carregados ao abrir a aba Cortesias. */
  readonly titulares = signal<string[] | null>(null);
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
  readonly validadeForaDoPeriodo = 'A validade do cupom deve estar dentro do período de vendas do evento.';
  /**
   * Um cupom começa a valer dentro do período de vendas (do início do primeiro lote
   * ao fim do último) e vence até o término do evento; o backend aplica a mesma regra.
   */
  periodoDoCupom() {
    const instante = (t: string) => new Date(t).getTime();
    const lotes = this.dados().lotes;
    return {
      inicioVendas: lotes.length ? Math.min(...lotes.map((l) => instante(l.vigencia.inicio))) : null,
      fimVendas: lotes.length ? Math.max(...lotes.map((l) => instante(l.vigencia.fim))) : null,
      termino: instante(this.dados().termino),
    };
  }
  readonly semPeriodoDeVendas = 'Cadastre um lote ou informe o início e o fim da campanha.';
  /** Datas em branco acompanham o período de vendas, como o backend faz. */
  campanhaSemPeriodo() {
    const { inicio, fim } = this.campanha;
    const p = this.periodoDoCupom();
    return (!inicio && p.inicioVendas === null) || (!fim && p.fimVendas === null);
  }
  campanhaForaDoPeriodo() {
    const p = this.periodoDoCupom();
    const i = this.campanha.inicio ? new Date(this.campanha.inicio).getTime() : p.inicioVendas;
    const f = this.campanha.fim ? new Date(this.campanha.fim).getTime() : p.fimVendas;
    if (i === null || f === null) return false;
    return (
      i >= f ||
      f > p.termino ||
      (p.inicioVendas !== null && i < p.inicioVendas) ||
      (p.fimVendas !== null && i >= p.fimVendas)
    );
  }
  /** Valores min/max dos campos de data, no formato do datetime-local. */
  campoData(instante: number | null) {
    if (instante === null) return null;
    const d = new Date(instante);
    const dois = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${dois(d.getMonth() + 1)}-${dois(d.getDate())}T${dois(d.getHours())}:${dois(d.getMinutes())}`;
  }
  private campanhaVazia() {
    return { codigo: '', tipo: 'PERCENTUAL', valor: 10, limite: 1, inicio: '', fim: '' };
  }
  mostrar(secao: string) {
    this.secao = secao;
    if (secao === 'Cortesias' && this.titulares() === null) {
      this.http.get<string[]>(ofertaUrl(this.dados().identificador) + '/cortesias/titulares').subscribe({
        next: (logins) => this.titulares.set(logins),
        error: () => this.titulares.set([]),
      });
    }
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
    if (this.campanhaSemPeriodo() || this.campanhaForaDoPeriodo()) return;
    const c = this.campanha;
    return this.acao(
      'campanhas/' + (this.editandoCampanha ? 'alterar' : 'cadastrar'),
      {
        codigo: c.codigo,
        tipoDesconto: c.tipo,
        valorDesconto: c.tipo === 'VALOR' ? { valor: c.valor } : null,
        percentualDesconto: c.tipo === 'PERCENTUAL' ? c.valor : null,
        limiteDeUsos: c.limite,
        vigencia: { inicio: c.inicio || null, fim: c.fim || null },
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
      { titular: this.titular },
      'Cortesia emitida.',
      () => (this.titular = ''),
    );
  }
}

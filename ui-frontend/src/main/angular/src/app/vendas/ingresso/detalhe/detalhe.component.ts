import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import * as QRCode from 'qrcode';
import { Observable } from 'rxjs';
import { ServicoAutenticacao, ServicoNotificacao } from '../../../../d5';
import { classeSeloIngresso, IngressoProjecao, IngressoRecurso, ROTULOS_SITUACAO_INGRESSO } from '../ingresso';
import { ServicoIngresso } from '../servico-ingresso';

type Acao = 'corrigir' | 'transferir' | 'cancelar' | null;

@Component({
  selector: 'app-ingresso-detalhe',
  imports: [DatePipe, FormsModule],
  templateUrl: './detalhe.component.html',
  styleUrl: './detalhe.component.scss',
})
export class DetalheComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoIngresso);
  private readonly servicoNotificacao = inject(ServicoNotificacao);
  private readonly servicoAutenticacao = inject(ServicoAutenticacao);

  protected readonly rotulos = ROTULOS_SITUACAO_INGRESSO;
  protected readonly classeSelo = classeSeloIngresso;

  protected readonly pedido = this.rota.snapshot.paramMap.get('pedido')!;
  protected readonly numero = Number(this.rota.snapshot.paramMap.get('ingresso'));
  protected readonly resumo = (this.rota.snapshot.data['ingressos'] as IngressoProjecao[]).find(
    i => i.pedido === this.pedido && i.ingresso === this.numero,
  );
  protected readonly ingresso = signal<IngressoRecurso>(this.rota.snapshot.data['ingresso'] as IngressoRecurso);
  protected readonly qrCode = signal<string | null>(null);
  protected readonly acao = signal<Acao>(null);
  protected readonly nome = signal('');
  protected readonly contato = signal('');

  protected readonly ehComprador = computed(
    () => this.resumo?.comprador === this.servicoAutenticacao.usuarioAtual(),
  );
  protected readonly valido = computed(() => this.ingresso().situacao === 'VALIDO');
  protected readonly historico = computed(() => [...this.ingresso().checkins].reverse());

  constructor() {
    this.desenharQrCode();
  }

  protected escolher(acao: Acao) {
    this.acao.set(acao);
    const atual = this.ingresso();
    this.nome.set(acao === 'corrigir' ? (atual.titularNome ?? '') : '');
    this.contato.set(acao === 'corrigir' ? (atual.titularContato ?? '') : '');
  }

  protected confirmarCorrecao() {
    this.executar(
      this.servico.corrigirNomeDoTitular(this.pedido, this.numero, this.nome()),
      'Nome do titular corrigido. O e-mail e o código de validação foram mantidos.',
    );
  }

  protected confirmarTransferencia() {
    this.executar(
      this.servico.transferir(this.pedido, this.numero, this.nome(), this.contato()),
      'Ingresso transferido. O código anterior deixou de valer.',
    );
  }

  protected confirmarCancelamento() {
    this.executar(
      this.servico.cancelar(this.pedido, this.numero),
      'Ingresso cancelado. A unidade voltou ao estoque do lote.',
    );
  }

  protected voltar() {
    this.roteador.navigate(['/vendas/ingresso']);
  }

  private executar(operacao: Observable<void>, mensagem: string) {
    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', mensagem);
        this.acao.set(null);
        this.recarregar();
      },
    });
  }

  private recarregar() {
    this.servico.consultar(this.pedido, this.numero).subscribe(recurso => {
      this.ingresso.set(recurso);
      this.desenharQrCode();
    });
  }

  private desenharQrCode() {
    const codigo = this.ingresso().codigoValidacao;
    if (!codigo || !this.valido()) {
      this.qrCode.set(null);
      return;
    }

    QRCode.toDataURL(codigo, { width: 220, margin: 1 }).then(url => this.qrCode.set(url));
  }
}

import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, effect, inject, OnDestroy, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import * as QRCode from 'qrcode';
import { Observable } from 'rxjs';
import { ServicoNotificacao } from '../../../../d5';
import { classeSeloPedido, Pedido, PedidoAutorizacoes, PedidoRecurso, ROTULOS_FORMA, ROTULOS_SITUACAO } from '../pedido';
import { ServicoPedido } from '../servico-pedido';

interface RascunhoTitular {
  nome: string;
  contato: string;
}

type ResultadoGateway = 'cartao-aprovado' | 'cartao-recusado' | 'pix-confirmado';

const MENSAGENS_GATEWAY: Record<ResultadoGateway, string> = {
  'cartao-aprovado': 'Pagamento aprovado. Ingressos emitidos!',
  'cartao-recusado': 'Pagamento recusado. Escolha outra forma de pagamento.',
  'pix-confirmado': 'PIX confirmado. Ingressos emitidos!',
};

@Component({
  selector: 'app-pedido-checkout',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink],
  templateUrl: './checkout.component.html',
  styleUrl: './checkout.component.scss',
})
export class CheckoutComponent implements OnDestroy {
  private readonly rota = inject(ActivatedRoute);
  private readonly roteador = inject(Router);
  private readonly servico = inject(ServicoPedido);
  private readonly servicoNotificacao = inject(ServicoNotificacao);

  protected readonly rotulosSituacao = ROTULOS_SITUACAO;
  protected readonly rotulosForma = ROTULOS_FORMA;
  protected readonly classeSelo = classeSeloPedido;

  private readonly recurso = this.rota.snapshot.data['recurso'] as PedidoRecurso;
  protected readonly pedido = signal<Pedido>(this.recurso.agregado);
  protected readonly autorizacoes = signal<PedidoAutorizacoes>(this.recurso.autorizacoes);
  protected readonly rascunhos = signal<RascunhoTitular[]>(this.rascunhosDe(this.recurso.agregado));
  protected readonly cupom = signal('');
  protected readonly agora = signal(Date.now());
  protected readonly qrCodes = signal<Record<string, string>>({});

  protected readonly aberto = computed(() => {
    const situacao = this.pedido().situacao;
    return situacao === 'AGUARDANDO_PAGAMENTO' || situacao === 'AGUARDANDO_APROVACAO';
  });
  protected readonly editavel = computed(() => this.pedido().situacao === 'AGUARDANDO_PAGAMENTO');
  protected readonly titularesCompletos = computed(() => this.pedido().ingressos.every(i => i.titular !== null));
  protected readonly restanteMs = computed(() =>
    Math.max(0, new Date(this.pedido().vencimento).getTime() - this.agora()),
  );
  protected readonly restante = computed(() => {
    const segundos = Math.floor(this.restanteMs() / 1000);
    return `${String(Math.floor(segundos / 60)).padStart(2, '0')}:${String(segundos % 60).padStart(2, '0')}`;
  });
  protected readonly vencida = computed(() => this.aberto() && this.restanteMs() === 0);

  private readonly geradorQr = effect(() => {
    for (const ingresso of this.pedido().ingressos) {
      const codigo = ingresso.codigoValidacao;
      if (codigo && !this.qrCodes()[codigo]) {
        QRCode.toDataURL(codigo, { width: 96, margin: 1 }).then(url =>
          this.qrCodes.update(atual => ({ ...atual, [codigo]: url })),
        );
      }
    }
  });

  private readonly cronometro = setInterval(() => this.agora.set(Date.now()), 1000);

  ngOnDestroy() {
    clearInterval(this.cronometro);
  }

  protected atualizarRascunho(indice: number, campo: keyof RascunhoTitular, valor: string) {
    this.rascunhos.update(atual => atual.map((r, i) => (i === indice ? { ...r, [campo]: valor } : r)));
  }

  protected salvarTitular(indice: number) {
    const rascunho = this.rascunhos()[indice];
    this.executar(
      this.servico.informarTitular(this.pedido().identificador, indice + 1, rascunho.nome, rascunho.contato),
      `Titular do ingresso ${indice + 1} salvo.`,
    );
  }

  protected aplicarCupom() {
    this.executar(this.servico.aplicarCupom(this.pedido().identificador, this.cupom()), 'Cupom aplicado.', () =>
      this.cupom.set(''),
    );
  }

  protected pagarComCartao() {
    this.executar(this.servico.pagarComCartao(this.pedido().identificador), 'Pagamento enviado para aprovação.');
  }

  protected gerarPix() {
    this.executar(this.servico.gerarCobrancaPix(this.pedido().identificador), 'Cobrança PIX gerada.');
  }

  protected simular(resultado: ResultadoGateway) {
    this.executar(this.servico.simular(this.pedido().identificador, resultado), MENSAGENS_GATEWAY[resultado]);
  }

  protected irParaPedidos() {
    this.roteador.navigate(['/vendas/pedido/pesquisa']);
  }

  private executar(operacao: Observable<void>, mensagem: string, aoConcluir?: () => void) {
    this.servicoNotificacao.limparTodas();
    operacao.subscribe({
      next: () => {
        this.servicoNotificacao.publicar('sucesso', mensagem);
        aoConcluir?.();
        this.recarregar();
      },
      error: () => this.recarregar(),
    });
  }

  private recarregar() {
    this.servico.visualizacao(this.pedido().identificador).subscribe(recurso => {
      this.pedido.set(recurso.agregado);
      this.autorizacoes.set(recurso.autorizacoes);
      this.rascunhos.update(atual =>
        recurso.agregado.ingressos.map((ingresso, i) =>
          ingresso.titular ? { ...ingresso.titular } : (atual[i] ?? { nome: '', contato: '' }),
        ),
      );
    });
  }

  private rascunhosDe(pedido: Pedido): RascunhoTitular[] {
    return pedido.ingressos.map(ingresso => (ingresso.titular ? { ...ingresso.titular } : { nome: '', contato: '' }));
  }
}

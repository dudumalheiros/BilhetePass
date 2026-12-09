import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { NotificacoesComponent } from '../d5/bootstrap/notificacoes.component';
import { ServicoAutenticacao } from '../d5';
import { EventoAutorizacoes } from './eventos/evento/evento';
import { PedidoAutorizacoes } from './vendas/pedido/pedido';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, NotificacoesComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);
  private readonly router = inject(Router);
  protected readonly trilha = signal('Início');

  constructor() {
    this.router.events
      .pipe(filter((evento): evento is NavigationEnd => evento instanceof NavigationEnd))
      .subscribe(evento => this.trilha.set(this.nomeDaTrilha(evento.urlAfterRedirects)));
  }

  protected podeGerenciarEventos(): boolean {
    return this.servicoAutenticacao.autorizacoesDe<EventoAutorizacoes>('evento')?.incluir === true;
  }

  protected podeConsultarIngresso(): boolean {
    return this.servicoAutenticacao.autorizacoesDe<PedidoAutorizacoes>('pedido')?.consultarIngresso === true;
  }

  protected podeValidarIngressos(): boolean {
    return this.servicoAutenticacao.autorizacoesDe<PedidoAutorizacoes>('pedido')?.registrarCheckin === true;
  }

  protected sair() {
    this.servicoAutenticacao.sair().subscribe(() => this.router.navigateByUrl('/login'));
  }

  private nomeDaTrilha(url: string): string {
    if (url.startsWith('/eventos/evento')) {
      return 'Organizador';
    }

    if (url.startsWith('/vendas/ingresso/portaria')) {
      return 'Equipe de entrada';
    }

    if (url.startsWith('/vendas')) {
      return 'Comprador';
    }

    if (url.startsWith('/comunidade/denuncia')) return 'Moderação';
    if (url.startsWith('/comunidade/publicacao')) return 'Comunidade';
    if (url.startsWith('/atendimento/autorizacao-de-categoria-especial')) return 'Categoria especial';

    if (url.startsWith('/atendimento/chamado')) {
      return 'Equipe autorizada';
    }

    return 'Início';
  }
}

import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ServicoAutenticacao } from '../../d5';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  template: `
    <div class="bp-pagina">
      <h1 class="bp-titulo">BilhetePass</h1>
      <p class="bp-subtitulo">
        {{ servicoAutenticacao.usuarioAtual() }} &bull; plataforma de venda de ingressos.
      </p>

      <div class="bp-colunas">
        <div class="bp-card">
          <h2 class="bp-card-titulo">Detalhes</h2>
          <div class="bp-bloco">
            <p class="bp-rotulo">Ambiente de demonstração</p>
            <p class="bp-texto">
              Os dados são fictícios. As operações abaixo usam os eventos e pedidos já cadastrados.
            </p>
          </div>
        </div>

        <div class="bp-card">
          <h2 class="bp-card-titulo">Ações disponíveis</h2>
          <div class="bp-acoes">
            @if (servicoAutenticacao.autorizacoesDe('evento')?.buscar) {
            <a class="bp-btn bp-btn-primario" routerLink="/eventos/evento/pesquisa">Painel do organizador</a>
            }
            @if (servicoAutenticacao.autorizacoesDe('chamado')?.buscar) {
            <a class="bp-btn" routerLink="/atendimento/chamado/pesquisa">Central de solicitações</a>
            }
          </div>
        </div>
      </div>
    </div>
  `,
})
export class InicioComponent {
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);
}

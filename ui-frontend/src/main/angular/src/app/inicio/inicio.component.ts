import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ServicoAutenticacao } from '../../d5';
import { ChamadoAutorizacoes } from '../atendimento/chamado/chamado';
import { EventoAutorizacoes } from '../eventos/evento/evento';
import { PedidoAutorizacoes } from '../vendas/pedido/pedido';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  templateUrl: './inicio.component.html',
  styleUrl: './inicio.component.scss',
})
export class InicioComponent {
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);

  private readonly evento = computed(() =>
    this.servicoAutenticacao.autorizacoesDe<EventoAutorizacoes>('evento')
  );

  private readonly chamado = computed(() =>
    this.servicoAutenticacao.autorizacoesDe<ChamadoAutorizacoes>('chamado')
  );

  protected readonly podeComprar = computed(
    () => this.servicoAutenticacao.autorizacoesDe<PedidoAutorizacoes>('pedido')?.reservar === true,
  );
  protected readonly podeValidar = computed(
    () => this.servicoAutenticacao.autorizacoesDe<PedidoAutorizacoes>('pedido')?.registrarCheckin === true,
  );
  protected readonly podeVerCategorias = computed(
    () => this.servicoAutenticacao.autorizacoesDe('autorizacaoDeCategoriaEspecial')?.buscar === true,
  );
  protected readonly podeVerComunidade = computed(
    () => this.servicoAutenticacao.autorizacoesDe('publicacao')?.buscar === true,
  );
  protected readonly podeVerDenuncias = computed(
    () => this.servicoAutenticacao.autorizacoesDe('denuncia')?.buscar === true,
  );
  protected readonly podeVerComunicados = computed(
    () => this.servicoAutenticacao.autorizacoesDe('comunicado')?.buscar === true,
  );
  protected readonly podeVerRepasses = computed(
    () => this.servicoAutenticacao.autorizacoesDe('repasse')?.buscar === true,
  );
  protected readonly podeAnalisarRepasses = computed(
    () => this.servicoAutenticacao.autorizacoesDe('repasse')?.alterar === true,
  );
  protected readonly podeVerLocacoes = computed(
    () => this.servicoAutenticacao.autorizacoesDe('locacao')?.buscar === true,
  );
  protected readonly podeVerPatrocinadores = computed(
    () => this.servicoAutenticacao.autorizacoesDe('patrocinador')?.buscar === true,
  );
  protected readonly podeVerModelos = computed(
    () => this.servicoAutenticacao.autorizacoesDe('modeloDeResposta')?.buscar === true,
  );
  protected readonly ehOrganizador = computed(() => this.evento()?.incluir === true);
  protected readonly ehEquipe = computed(() => this.chamado()?.decidir === true);
  protected readonly ehComprador = computed(() => this.chamado()?.incluir === true);
  protected readonly podeVerEventos = computed(() => this.evento()?.buscar === true);
  protected readonly podeVerChamados = computed(() => this.chamado()?.buscar === true);
}

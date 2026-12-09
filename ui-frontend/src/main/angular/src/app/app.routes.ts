import { inject } from '@angular/core';
import { PedidoAutorizacoes } from './vendas/pedido/pedido';
import { Router, Routes } from '@angular/router';
import { guardaAutenticacao, ServicoAutenticacao } from '../d5';
import {
  resolvedorAlteracao as resolvedorAlteracaoEvento,
  resolvedorExclusao as resolvedorExclusaoEvento,
  resolvedorLocais,
  resolvedorPesquisa as resolvedorPesquisaEvento,
} from './eventos/evento/servico-evento';
import {
  resolvedorPesquisa as resolvedorPesquisaChamado,
  resolvedorVisualizacao as resolvedorVisualizacaoChamado,
} from './atendimento/chamado/servico-chamado';
import {
  resolvedorAlteracao as resolvedorAlteracaoModelo,
  resolvedorPesquisa as resolvedorPesquisaModelo,
} from './atendimento/modelo-de-resposta/servico-modelo-de-resposta';
import {
  resolvedorAlteracao as resolvedorAlteracaoPatrocinador,
  resolvedorPesquisa as resolvedorPesquisaPatrocinador,
} from './eventos/patrocinador/servico-patrocinador';

import {
  resolvedorEventos as resolvedorEventosCompra,
  resolvedorPesquisa as resolvedorPesquisaPedido,
  resolvedorVisualizacao as resolvedorVisualizacaoPedido,
} from './vendas/pedido/servico-pedido';
import { resolvedorIngresso, resolvedorMeusIngressos } from './vendas/ingresso/servico-ingresso';
import { resolvedorPesquisa as resolvedorPesquisaFila } from './vendas/fila-espera/servico-fila-espera';

import { resolverRascunho } from './eventos/programacao-do-evento/programacao';
import { resolverComunicacao, resolverRepasses, resolverLocacoes } from './compartilhado/consultas-novos-subdominios';
import { eventosNaoEncerrados, resolverOferta, resolverSolicitacoes, resolverAut, resolverConversa, resolverDenuncias, resolverHistorico } from './compartilhado/consultas';

export const routes: Routes = [
  {
    path: 'eventos/programacao-do-evento/:identificador/rascunho',
    canActivate: [guardaAutenticacao],
    runGuardsAndResolvers: 'always',
    resolve: { recurso: resolverRascunho },
    loadComponent: () =>
      import('./eventos/programacao-do-evento/rascunho/rascunho.component').then(m => m.RascunhoComponent),
  },
  {
    path:'eventos/evento/:identificador/oferta',
    canActivate:[guardaAutenticacao],
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverOferta},
    loadComponent:()=>import('./eventos/evento/oferta/oferta.component').then(m=>m.OfertaComponent)
  },
  {
    path:'atendimento/autorizacao-de-categoria-especial/pesquisa',
    canActivate:[guardaAutenticacao],
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverSolicitacoes,eventos:eventosNaoEncerrados},
    loadComponent:()=>import('./atendimento/autorizacao-de-categoria-especial/pesquisa.component').then(m=>m.PesquisaComponent)
  },
  {
    path:'atendimento/autorizacao-de-categoria-especial/:identificador/alteracao',
    canActivate:[guardaAutenticacao],
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverAut},
    loadComponent:()=>import('./atendimento/autorizacao-de-categoria-especial/analise.component').then(m=>m.AnaliseComponent)
  },
  {
    path:'comunidade/publicacao/pesquisa',
    
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverConversa},
    loadComponent:()=>import('./comunidade/publicacao/pesquisa.component').then(m=>m.PesquisaComponent)
  },
  {
    path:'comunidade/denuncia/pesquisa',
    canActivate:[guardaAutenticacao],
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverDenuncias},
    loadComponent:()=>import('./comunidade/denuncia/pesquisa.component').then(m=>m.PesquisaComponent)
  },
  {
    path:'comunidade/denuncia/:identificador/historico',
    canActivate:[guardaAutenticacao],
    runGuardsAndResolvers:'always',
    resolve:{recurso:resolverHistorico},
    loadComponent:()=>import('./comunidade/denuncia/historico.component').then(m=>m.HistoricoComponent)
  },
  {
    path: 'comunicacao/comunicado/pesquisa',
    canActivate: [guardaAutenticacao],
    runGuardsAndResolvers: 'always',
    resolve: { recurso: resolverComunicacao },
    loadComponent: () => import('./comunicacao/comunicado/pesquisa.component').then(m => m.PesquisaComponent),
  },
  {
    path: 'financeiro/repasse/pesquisa',
    canActivate: [guardaAutenticacao],
    runGuardsAndResolvers: 'always',
    resolve: { recurso: resolverRepasses },
    loadComponent: () => import('./financeiro/repasse/pesquisa.component').then(m => m.PesquisaComponent),
  },
  {
    path: 'espacos/locacao/pesquisa',
    canActivate: [guardaAutenticacao],
    runGuardsAndResolvers: 'always',
    resolve: { recurso: resolverLocacoes },
    loadComponent: () => import('./espacos/locacao/pesquisa.component').then(m => m.PesquisaComponent),
  },
  {
    path: 'login',
    loadComponent: () => import('./login/login.component').then(m => m.LoginComponent),
  },
  {
    path: '',
    redirectTo: 'inicio',
    pathMatch: 'full',
  },
  {
    path: 'inicio',
    canActivate: [guardaAutenticacao],
    loadComponent: () => import('./inicio/inicio.component').then(m => m.InicioComponent),
  },
  {
    path: 'eventos/evento',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaEvento },
        loadComponent: () => import('./eventos/evento/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
      {
        path: 'inclusao',
        resolve: { locais: resolvedorLocais },
        loadComponent: () => import('./eventos/evento/inclusao/inclusao.component').then(m => m.InclusaoComponent),
      },
      {
        path: ':identificador/alteracao',
        resolve: { recurso: resolvedorAlteracaoEvento, locais: resolvedorLocais },
        loadComponent: () => import('./eventos/evento/alteracao/alteracao.component').then(m => m.AlteracaoComponent),
      },
      {
        path: ':identificador/exclusao',
        resolve: { recurso: resolvedorExclusaoEvento },
        loadComponent: () => import('./eventos/evento/exclusao/exclusao.component').then(m => m.ExclusaoComponent),
      },
    ],
  },
  {
    path: 'atendimento/modelo-de-resposta',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaModelo },
        runGuardsAndResolvers: 'always',
        loadComponent: () =>
          import('./atendimento/modelo-de-resposta/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
      {
        path: 'inclusao',
        loadComponent: () =>
          import('./atendimento/modelo-de-resposta/edicao/edicao.component').then(m => m.EdicaoComponent),
      },
      {
        path: ':identificador/alteracao',
        resolve: { recurso: resolvedorAlteracaoModelo },
        loadComponent: () =>
          import('./atendimento/modelo-de-resposta/edicao/edicao.component').then(m => m.EdicaoComponent),
      },
    ],
  },
  {
    path: 'eventos/patrocinador',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaPatrocinador },
        runGuardsAndResolvers: 'always',
        loadComponent: () =>
          import('./eventos/patrocinador/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
      {
        path: 'inclusao',
        loadComponent: () => import('./eventos/patrocinador/edicao/edicao.component').then(m => m.EdicaoComponent),
      },
      {
        path: ':identificador/alteracao',
        resolve: { recurso: resolvedorAlteracaoPatrocinador },
        loadComponent: () => import('./eventos/patrocinador/edicao/edicao.component').then(m => m.EdicaoComponent),
      },
    ],
  },
  {
    path: 'atendimento/chamado',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaChamado },
        loadComponent: () =>
          import('./atendimento/chamado/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
      {
        path: 'inclusao',
        loadComponent: () =>
          import('./atendimento/chamado/inclusao/inclusao.component').then(m => m.InclusaoComponent),
      },
      {
        path: ':identificador/visualizacao',
        resolve: { recurso: resolvedorVisualizacaoChamado },
        loadComponent: () =>
          import('./atendimento/chamado/visualizacao/visualizacao.component').then(m => m.VisualizacaoComponent),
      },
    ],
  },
  {
    path: 'vendas/pedido',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaPedido },
        loadComponent: () => import('./vendas/pedido/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
      {
        path: 'comprar',
        canActivate: [() => inject(ServicoAutenticacao).autorizacoesDe<PedidoAutorizacoes>('pedido')?.reservar === true
          || inject(Router).createUrlTree(['/inicio'])],
        resolve: { eventos: resolvedorEventosCompra },
        loadComponent: () => import('./vendas/pedido/comprar/comprar.component').then(m => m.ComprarComponent),
      },
      {
        path: ':identificador/checkout',
        resolve: { recurso: resolvedorVisualizacaoPedido },
        loadComponent: () => import('./vendas/pedido/checkout/checkout.component').then(m => m.CheckoutComponent),
      },
    ],
  },
  {
    path: 'vendas/ingresso',
    canActivate: [guardaAutenticacao],
    children: [
      {
        path: '',
        resolve: { ingressos: resolvedorMeusIngressos },
        loadComponent: () =>
          import('./vendas/ingresso/meus-ingressos/meus-ingressos.component').then(m => m.MeusIngressosComponent),
      },
      {
        path: 'portaria',
        resolve: { eventos: resolvedorEventosCompra },
        loadComponent: () =>
          import('./vendas/ingresso/portaria/portaria.component').then(m => m.PortariaComponent),
      },
      {
        path: ':pedido/:ingresso',
        resolve: { ingresso: resolvedorIngresso, ingressos: resolvedorMeusIngressos },
        loadComponent: () =>
          import('./vendas/ingresso/detalhe/detalhe.component').then(m => m.DetalheComponent),
      },
    ],
  },
  {
    path: 'vendas/fila-espera',
    canActivate: [guardaAutenticacao],
    children: [
      { path: '', redirectTo: 'pesquisa', pathMatch: 'full' },
      {
        path: 'pesquisa',
        resolve: { recurso: resolvedorPesquisaFila },
        loadComponent: () =>
          import('./vendas/fila-espera/pesquisa/pesquisa.component').then(m => m.PesquisaComponent),
      },
    ],
  },
];

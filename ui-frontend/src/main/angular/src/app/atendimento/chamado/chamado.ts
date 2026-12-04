export type TipoChamado = 'DUVIDA' | 'REEMBOLSO' | 'CATEGORIA_ESPECIAL';
export type SituacaoChamado = 'ABERTO' | 'EM_ANALISE' | 'ENCERRADO';
export type AutorMensagem = 'COMPRADOR' | 'ATENDENTE';

export interface Mensagem {
  autor: AutorMensagem;
  texto: string;
  enviadaEm: string;
}

export interface Chamado {
  identificador: string;
  pedido: string;
  evento: string;
  comprador: string;
  tipo: TipoChamado;
  situacao: SituacaoChamado;
  abertoEm: string;
  mensagens: Mensagem[];
}

export interface ChamadoAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  responder: boolean;
  encerrar: boolean;
  decidir: boolean;
}

export interface ChamadoProjecao {
  identificador: string;
  pedido: string;
  comprador: string;
  tipo: TipoChamado;
  situacao: SituacaoChamado;
  abertoEm: string;
}

export interface ChamadoConsulta {
  ordenacao: string | null;
  descendente: boolean;
  indicePagina: number;
  tamanhoPagina: number;
  comprador: string | null;
  tipo: TipoChamado | null;
  situacao: SituacaoChamado | null;
}

export interface ChamadoRecurso {
  agregado: Chamado;
  autorizacoes: ChamadoAutorizacoes;
}

export interface ChamadoPesquisaRecurso {
  consulta: ChamadoConsulta;
  resultado: {
    projecoes: ChamadoProjecao[];
    total: number;
  };
}

export const TIPOS: TipoChamado[] = ['DUVIDA', 'REEMBOLSO', 'CATEGORIA_ESPECIAL'];
export const SITUACOES: SituacaoChamado[] = ['ABERTO', 'EM_ANALISE', 'ENCERRADO'];

export const ROTULOS_TIPO: Record<TipoChamado, string> = {
  DUVIDA: 'Dúvida',
  REEMBOLSO: 'Reembolso',
  CATEGORIA_ESPECIAL: 'Categoria especial',
};

export const ROTULOS_SITUACAO: Record<SituacaoChamado, string> = {
  ABERTO: 'Aberto',
  EM_ANALISE: 'Em análise',
  ENCERRADO: 'Encerrado',
};

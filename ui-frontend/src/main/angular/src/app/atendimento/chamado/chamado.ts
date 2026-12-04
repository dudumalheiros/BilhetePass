export type TipoChamado = 'DUVIDA' | 'REEMBOLSO';
export type MotivoReembolso =
  | 'IMPOSSIBILIDADE_DE_COMPARECIMENTO'
  | 'COMPRA_EM_DUPLICIDADE'
  | 'DESISTENCIA'
  | 'OUTRO';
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
  assunto: string;
  tipo: TipoChamado;
  motivo: MotivoReembolso | null;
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
  assunto: string;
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

export const TIPOS: TipoChamado[] = ['DUVIDA', 'REEMBOLSO'];
export const MOTIVOS: MotivoReembolso[] = [
  'IMPOSSIBILIDADE_DE_COMPARECIMENTO',
  'COMPRA_EM_DUPLICIDADE',
  'DESISTENCIA',
  'OUTRO',
];

export const ROTULOS_MOTIVO: Record<MotivoReembolso, string> = {
  IMPOSSIBILIDADE_DE_COMPARECIMENTO: 'Impossibilidade de comparecimento',
  COMPRA_EM_DUPLICIDADE: 'Compra em duplicidade',
  DESISTENCIA: 'Desistência',
  OUTRO: 'Outro motivo',
};
export const SITUACOES: SituacaoChamado[] = ['ABERTO', 'EM_ANALISE', 'ENCERRADO'];

export const ROTULOS_TIPO: Record<TipoChamado, string> = {
  DUVIDA: 'Dúvida',
  REEMBOLSO: 'Reembolso',
};

export const ROTULOS_SITUACAO: Record<SituacaoChamado, string> = {
  ABERTO: 'Aberto',
  EM_ANALISE: 'Em análise',
  ENCERRADO: 'Encerrado',
};

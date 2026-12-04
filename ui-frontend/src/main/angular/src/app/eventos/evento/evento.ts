export type SituacaoEvento = 'RASCUNHO' | 'PUBLICADO' | 'CANCELADO';

export interface Dinheiro {
  valor: number;
}

export interface Periodo {
  inicio: string;
  fim: string;
}

export interface Lote {
  identificador: string;
  nome: string;
  quantidade: number;
  preco: Dinheiro;
  vigencia: Periodo;
}

export interface Cupom {
  codigo: string;
  tipoDesconto: 'PERCENTUAL' | 'VALOR';
  desconto: Dinheiro;
  vigencia: Periodo;
}

export interface Evento {
  identificador: string;
  nome: string;
  descricao: string;
  local: string;
  data: string;
  situacao: SituacaoEvento;
  lotes: Lote[];
  cupons: Cupom[];
}

export interface EventoAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  publicar: boolean;
  reagendar: boolean;
  cancelar: boolean;
}

export interface EventoProjecao {
  identificador: string;
  nome: string;
  local: string;
  data: string;
  situacao: SituacaoEvento;
}

export interface EventoConsulta {
  ordenacao: string | null;
  descendente: boolean;
  indicePagina: number;
  tamanhoPagina: number;
  nome: string | null;
  situacao: SituacaoEvento | null;
}

export interface EventoRecurso {
  agregado: Evento;
  autorizacoes: EventoAutorizacoes;
}

export interface EventoPesquisaRecurso {
  consulta: EventoConsulta;
  resultado: {
    projecoes: EventoProjecao[];
    total: number;
  };
}

export const SITUACOES: SituacaoEvento[] = ['RASCUNHO', 'PUBLICADO', 'CANCELADO'];

export const ROTULOS_SITUACAO: Record<SituacaoEvento, string> = {
  RASCUNHO: 'Rascunho',
  PUBLICADO: 'Publicado',
  CANCELADO: 'Cancelado',
};

export function eventoVazio(): Evento {
  return {
    identificador: '',
    nome: '',
    descricao: '',
    local: '',
    data: '',
    situacao: 'RASCUNHO',
    lotes: [],
    cupons: [],
  };
}

export function loteVazio(): Lote {
  return {
    identificador: '',
    nome: '',
    quantidade: 0,
    preco: { valor: 0 },
    vigencia: { inicio: '', fim: '' },
  };
}

export interface LocalProjecao {
  identificador: string;
  nome: string;
  capacidade: number;
}

export type SituacaoEvento = 'RASCUNHO' | 'PUBLICADO' | 'CANCELADO';
export type CategoriaEvento = 'FESTIVAL' | 'SHOW' | 'TEATRO' | 'ESPORTE' | 'CONGRESSO';
export type ClassificacaoEtaria =
  | 'LIVRE'
  | 'DEZ_ANOS'
  | 'DOZE_ANOS'
  | 'QUATORZE_ANOS'
  | 'DEZESSEIS_ANOS'
  | 'DEZOITO_ANOS';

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
  codigoTipo: string;
  encerrado: boolean;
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
  categoria: CategoriaEvento;
  classificacaoEtaria: ClassificacaoEtaria;
  local: string;
  inicio: string;
  termino: string;
  situacao: SituacaoEvento;
  lotes: Lote[];
  cupons: Cupom[];
  tipos: TipoIngresso[];
  cotaCortesias: number;
  cortesiasEmitidas: number;
}

export interface TipoIngresso {
  codigo: string;
  nome: string;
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
  categoria: CategoriaEvento;
  local: string;
  inicio: string;
  termino: string;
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

export const CATEGORIAS: CategoriaEvento[] = ['FESTIVAL', 'SHOW', 'TEATRO', 'ESPORTE', 'CONGRESSO'];

export const ROTULOS_CATEGORIA: Record<CategoriaEvento, string> = {
  FESTIVAL: 'Festival',
  SHOW: 'Show',
  TEATRO: 'Teatro',
  ESPORTE: 'Esporte',
  CONGRESSO: 'Congresso',
};

export const CLASSIFICACOES: ClassificacaoEtaria[] = [
  'LIVRE',
  'DEZ_ANOS',
  'DOZE_ANOS',
  'QUATORZE_ANOS',
  'DEZESSEIS_ANOS',
  'DEZOITO_ANOS',
];

export const ROTULOS_CLASSIFICACAO: Record<ClassificacaoEtaria, string> = {
  LIVRE: 'Livre',
  DEZ_ANOS: '10 anos',
  DOZE_ANOS: '12 anos',
  QUATORZE_ANOS: '14 anos',
  DEZESSEIS_ANOS: '16 anos',
  DEZOITO_ANOS: '18 anos',
};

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
    categoria: 'SHOW',
    classificacaoEtaria: 'LIVRE',
    local: '',
    inicio: '',
    termino: '',
    situacao: 'RASCUNHO',
    lotes: [],
    cupons: [],
    tipos: [{ codigo: 'GERAL', nome: 'GERAL' }],
    cotaCortesias: 0,
    cortesiasEmitidas: 0,
  };
}

export function loteVazio(): Lote {
  return {
    identificador: '',
    nome: '',
    quantidade: 0,
    preco: { valor: 0 },
    vigencia: { inicio: '', fim: '' },
    codigoTipo: 'GERAL',
    encerrado: false,
  };
}

export interface LocalProjecao {
  identificador: string;
  nome: string;
  capacidade: number;
}

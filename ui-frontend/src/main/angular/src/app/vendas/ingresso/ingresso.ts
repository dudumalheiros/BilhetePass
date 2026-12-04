export type SituacaoIngresso = 'VALIDO' | 'UTILIZADO' | 'CANCELADO' | 'INVALIDADO';

export interface IngressoProjecao {
  pedido: string;
  ingresso: number;
  comprador: string;
  evento: string;
  eventoNome: string;
  eventoInicio: string;
  lote: string;
  loteNome: string;
  categoria: string | null;
  titularNome: string | null;
  titularContato: string | null;
  situacao: SituacaoIngresso;
  codigoValidacao: string | null;
}

export interface RegistroCheckin {
  registradoEm: string;
  operador: string;
  revertidoEm: string | null;
  revertidoPor: string | null;
  revertido: boolean;
}

export interface IngressoRecurso {
  ingresso: number;
  lote: string;
  categoria: string | null;
  titularNome: string | null;
  titularContato: string | null;
  codigoValidacao: string | null;
  situacao: SituacaoIngresso;
  transferivel: boolean;
  checkins: RegistroCheckin[];
}

export interface LeituraRecurso {
  pedido: string;
  ingresso: number;
  titular: string;
  lote: string;
  registradoEm: string;
}

export const ROTULOS_SITUACAO_INGRESSO: Record<SituacaoIngresso, string> = {
  VALIDO: 'Válido',
  UTILIZADO: 'Utilizado',
  CANCELADO: 'Cancelado',
  INVALIDADO: 'Invalidado',
};

export function classeSeloIngresso(situacao: SituacaoIngresso): string {
  switch (situacao) {
    case 'VALIDO':
      return 'bp-selo-verde';
    case 'UTILIZADO':
      return 'bp-selo-roxo';
    case 'CANCELADO':
      return 'bp-selo-neutro';
    default:
      return 'bp-selo-vermelho';
  }
}

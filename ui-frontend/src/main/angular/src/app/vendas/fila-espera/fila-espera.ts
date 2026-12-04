export type SituacaoFilaEspera = 'AGUARDANDO' | 'OFERTADA' | 'ACEITA' | 'ENCERRADA';

export interface FilaEsperaProjecao {
  identificador: string;
  comprador: string;
  lote: string;
  entradaEm: string;
  situacao: SituacaoFilaEspera;
  ofertaVenceEm: string | null;
}

export interface FilaEsperaPesquisaRecurso {
  consulta: { comprador: string | null; lote: string | null; situacao: SituacaoFilaEspera | null };
  resultado: { projecoes: FilaEsperaProjecao[]; total: number };
}

export const ROTULOS_SITUACAO_FILA: Record<SituacaoFilaEspera, string> = {
  AGUARDANDO: 'Aguardando vaga',
  OFERTADA: 'Vaga ofertada',
  ACEITA: 'Oferta aceita',
  ENCERRADA: 'Encerrada',
};

export function classeSeloFila(situacao: SituacaoFilaEspera): string {
  switch (situacao) {
    case 'OFERTADA':
      return 'bp-selo-ambar';
    case 'AGUARDANDO':
      return 'bp-selo-roxo';
    case 'ACEITA':
      return 'bp-selo-verde';
    default:
      return 'bp-selo-neutro';
  }
}

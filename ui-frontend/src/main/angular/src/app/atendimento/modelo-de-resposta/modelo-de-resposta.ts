import { TipoChamado } from '../chamado/chamado';

export { ROTULOS_TIPO, TIPOS } from '../chamado/chamado';

export const TAMANHO_TITULO = 80;
export const TAMANHO_TEXTO = 1000;

export interface ModeloDeResposta {
  identificador: string | null;
  titulo: string;
  tipo: TipoChamado;
  texto: string;
  ativo: boolean;
}

export interface ModeloDeRespostaAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
}

export interface ModeloDeRespostaRecurso {
  agregado: ModeloDeResposta;
  autorizacoes: ModeloDeRespostaAutorizacoes;
}

export interface ModeloDeRespostaProjecao {
  identificador: string;
  titulo: string;
  tipo: TipoChamado;
  texto: string;
  ativo: boolean;
}

export interface ModeloDeRespostaConsulta {
  titulo: string | null;
  tipo: TipoChamado | null;
  ativo: boolean | null;
}

export interface ModeloDeRespostaPesquisaRecurso {
  consulta: ModeloDeRespostaConsulta;
  resultado: {
    projecoes: ModeloDeRespostaProjecao[];
    total: number;
  };
}

export function modeloVazio(): ModeloDeResposta {
  return { identificador: null, titulo: '', tipo: 'DUVIDA', texto: '', ativo: true };
}

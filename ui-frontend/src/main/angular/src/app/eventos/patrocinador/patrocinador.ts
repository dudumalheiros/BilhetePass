export type CotaPatrocinio = 'OURO' | 'PRATA' | 'BRONZE';

export const COTAS: CotaPatrocinio[] = ['OURO', 'PRATA', 'BRONZE'];

export const ROTULOS_COTA: Record<CotaPatrocinio, string> = {
  OURO: 'Ouro',
  PRATA: 'Prata',
  BRONZE: 'Bronze',
};

export interface Patrocinador {
  identificador: string | null;
  razaoSocial: string;
  nomeFantasia: string;
  cnpj: string;
  cota: CotaPatrocinio;
  site: string | null;
  ativo: boolean;
}

export interface PatrocinadorAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
}

export interface PatrocinadorRecurso {
  agregado: Patrocinador;
  autorizacoes: PatrocinadorAutorizacoes;
}

export interface PatrocinadorProjecao {
  identificador: string;
  nomeFantasia: string;
  razaoSocial: string;
  cnpj: string;
  cota: CotaPatrocinio;
  site: string | null;
  ativo: boolean;
}

export interface PatrocinadorPesquisaRecurso {
  resultado: {
    projecoes: PatrocinadorProjecao[];
    total: number;
  };
}

export function patrocinadorVazio(): Patrocinador {
  return { identificador: null, razaoSocial: '', nomeFantasia: '', cnpj: '', cota: 'BRONZE', site: null, ativo: true };
}

export function formatarCnpj(cnpj: string): string {
  return cnpj.length === 14
    ? `${cnpj.slice(0, 2)}.${cnpj.slice(2, 5)}.${cnpj.slice(5, 8)}/${cnpj.slice(8, 12)}-${cnpj.slice(12)}`
    : cnpj;
}

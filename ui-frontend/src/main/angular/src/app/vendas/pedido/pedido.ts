export type SituacaoPedido = 'AGUARDANDO_PAGAMENTO' | 'AGUARDANDO_APROVACAO' | 'APROVADO' | 'EXPIRADO';
export type FormaPagamento = 'CARTAO' | 'PIX';

export interface Dinheiro {
  valor: number;
}

export interface Titular {
  nome: string;
  contato: string;
}

export interface PedidoIngresso {
  lote: string;
  categoria: string | null;
  preco: Dinheiro;
  titular: Titular | null;
  codigoValidacao: string | null;
}

export interface Pedido {
  identificador: string;
  comprador: string;
  evento: string;
  ingressos: PedidoIngresso[];
  cupom: string | null;
  desconto: Dinheiro;
  criadoEm: string;
  situacao: SituacaoPedido;
  formaPagamento: FormaPagamento | null;
  cobrancaPixGerada: boolean;
  subtotal: Dinheiro;
  total: Dinheiro;
  vencimento: string;
}

export interface PedidoAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  reservar: boolean;
  informarTitular: boolean;
  aplicarCupom: boolean;
  pagarComCartao: boolean;
  gerarCobrancaPix: boolean;
  recusarPagamento: boolean;
  aprovarPagamento: boolean;
  confirmarPix: boolean;
  expirar: boolean;
  consultarIngresso: boolean;
  corrigirTitular: boolean;
  transferirIngresso: boolean;
  cancelarIngresso: boolean;
  registrarCheckin: boolean;
  reverterCheckin: boolean;
}

export interface PedidoRecurso {
  agregado: Pedido;
  autorizacoes: PedidoAutorizacoes;
}

export interface PedidoProjecao {
  identificador: string;
  comprador: string;
  evento: string;
  eventoNome: string;
  situacao: SituacaoPedido;
  formaPagamento: FormaPagamento | null;
  criadoEm: string;
  quantidade: number;
  total: number;
}

export interface PedidoPesquisaRecurso {
  consulta: { comprador: string | null; evento: string | null; situacao: SituacaoPedido | null };
  resultado: { projecoes: PedidoProjecao[]; total: number };
}

export interface LoteDisponivel {
  identificador: string;
  nome: string;
  preco: number;
  quantidade: number;
  livres: number;
  vigente: boolean;
  vigenciaInicio: string;
  vigenciaFim: string;
  esgotado: boolean;
}

export interface Selecao {
  lote: string;
  quantidade: number;
  categoria: string | null;
}

export const SITUACOES: SituacaoPedido[] = ['AGUARDANDO_PAGAMENTO', 'AGUARDANDO_APROVACAO', 'APROVADO', 'EXPIRADO'];

export const ROTULOS_SITUACAO: Record<SituacaoPedido, string> = {
  AGUARDANDO_PAGAMENTO: 'Aguardando pagamento',
  AGUARDANDO_APROVACAO: 'Aguardando aprovação',
  APROVADO: 'Aprovado',
  EXPIRADO: 'Expirado',
};

export const ROTULOS_FORMA: Record<FormaPagamento, string> = {
  CARTAO: 'Cartão',
  PIX: 'PIX',
};

export function classeSeloPedido(situacao: SituacaoPedido): string {
  switch (situacao) {
    case 'APROVADO':
      return 'bp-selo-verde';
    case 'AGUARDANDO_PAGAMENTO':
      return 'bp-selo-roxo';
    case 'AGUARDANDO_APROVACAO':
      return 'bp-selo-ambar';
    default:
      return 'bp-selo-neutro';
  }
}

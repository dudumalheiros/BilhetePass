package school.cesar.bilhetepass.dominio.espacos.locacao.spi;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;

// Fronteira com o meio de pagamento externo. A implementação do projeto é simulada.
public interface IGatewayPagamento {
	// Devolve o protocolo da cobrança aprovada.
	String cobrar(Locacao.FormaPagamento forma, Dinheiro valor);
}

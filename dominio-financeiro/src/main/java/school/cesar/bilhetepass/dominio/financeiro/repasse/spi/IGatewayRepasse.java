package school.cesar.bilhetepass.dominio.financeiro.repasse.spi;

import school.cesar.bilhetepass.dominio.Dinheiro;

// Fronteira com o sistema financeiro externo. A implementação do projeto é simulada.
public interface IGatewayRepasse {
	// Devolve o protocolo da transferência.
	String transferir(String chavePix, Dinheiro valor);
}

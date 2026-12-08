package school.cesar.bilhetepass.dominio.financeiro.repasse.spi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import school.cesar.bilhetepass.dominio.Dinheiro;

public interface IEventoFinanceiroConsulta {
	boolean integraEquipe(String usuario, String evento);

	boolean integraAlgumaEquipe(String usuario);

	Optional<LocalDateTime> termino(String evento);

	// Soma dos ingressos de pedidos aprovados, descontados os cupons aplicados.
	Dinheiro arrecadacao(String evento);

	List<EventoFinanceiro> eventosDaEquipe(String usuario);

	record EventoFinanceiro(String identificador, String nome, LocalDateTime termino, Dinheiro arrecadacao) {
	}
}

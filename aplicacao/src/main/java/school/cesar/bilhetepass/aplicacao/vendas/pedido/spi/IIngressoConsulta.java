package school.cesar.bilhetepass.aplicacao.vendas.pedido.spi;

import java.util.List;
import java.util.Optional;

import school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao;

public interface IIngressoConsulta {
	/**
	 * Lista os ingressos emitidos que o usuário comprou ou dos quais é titular,
	 * este identificado pelo e-mail.
	 */
	List<IngressoProjecao> listarDoUsuario(String usuario, Optional<String> email);

	/**
	 * Lista os ingressos emitidos do evento, sem o código de validação, para a
	 * conferência da equipe de entrada.
	 */
	List<IngressoProjecao> listarDoEvento(String evento);
}

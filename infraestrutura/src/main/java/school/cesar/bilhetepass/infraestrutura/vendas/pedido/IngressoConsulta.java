package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.IIngressoConsulta;

@Component
public class IngressoConsulta implements IIngressoConsulta {
	private final IPedidoRepositorioJpa repositorioJpa;

	public IngressoConsulta(IPedidoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	@Transactional(readOnly = true)
	public List<IngressoProjecao> listarDoUsuario(String usuario, Optional<String> email) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(email);

		return repositorioJpa.listarIngressosDoUsuario(usuario, email.orElse(null));
	}

	@Override
	@Transactional(readOnly = true)
	public List<IngressoProjecao> listarDoEvento(String evento) {
		Objects.requireNonNull(evento);

		return repositorioJpa.listarIngressosDoEvento(evento).stream().map(IngressoProjecao::semCodigo).toList();
	}
}

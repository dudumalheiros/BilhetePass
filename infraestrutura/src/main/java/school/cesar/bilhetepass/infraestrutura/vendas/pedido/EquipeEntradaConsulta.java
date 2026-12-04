package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEquipeEntradaConsulta;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.EquipeJpaId;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.IEquipeRepositorioJpa;

/**
 * A equipe de entrada de um evento é a mesma equipe do evento já vinculada no
 * atendimento.
 */
@Component
public class EquipeEntradaConsulta implements IEquipeEntradaConsulta {
	private final IEquipeRepositorioJpa repositorioJpa;

	public EquipeEntradaConsulta(IEquipeRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public boolean integraEquipe(String usuario, EventoIdentificador evento) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(evento);

		return repositorioJpa.existsById(new EquipeJpaId(usuario, evento.toString()));
	}

	@Override
	public boolean integraAlgumaEquipe(String usuario) {
		Objects.requireNonNull(usuario);

		return repositorioJpa.existsByUsuario(usuario);
	}
}

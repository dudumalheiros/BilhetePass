package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;

@Component
public class EquipeConsulta implements IEquipeConsulta {
	private final IEquipeRepositorioJpa repositorioJpa;

	public EquipeConsulta(IEquipeRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public boolean atendeEvento(String usuario, EventoIdentificador evento) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(evento);

		return repositorioJpa.existsById(new EquipeJpaId(usuario, evento.toString()));
	}
}

package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.Objects;

import org.springframework.stereotype.Component;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.ILocalConsulta;

@Component
public class LocalConsulta implements ILocalConsulta {
	private final ILocalRepositorioJpa repositorioJpa;

	public LocalConsulta(ILocalRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public boolean existe(LocalIdentificador local) {
		Objects.requireNonNull(local);

		return repositorioJpa.existsById(local.toString());
	}

	@Override
	public int buscarCapacidade(LocalIdentificador local) {
		Objects.requireNonNull(local);

		return repositorioJpa.findById(local.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				String.format(EventoServico.LOCAL_INEXISTENTE_MODELO, local))).getCapacidade();
	}
}

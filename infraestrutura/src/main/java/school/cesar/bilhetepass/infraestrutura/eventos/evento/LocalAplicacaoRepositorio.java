package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.aplicacao.eventos.evento.LocalProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.spi.ILocalAplicacaoRepositorio;

@Component
public class LocalAplicacaoRepositorio implements ILocalAplicacaoRepositorio {
	private final ILocalRepositorioJpa repositorioJpa;

	public LocalAplicacaoRepositorio(ILocalRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public List<LocalProjecao> listar() {
		return repositorioJpa.findAll().stream()
				.map(jpa -> new LocalProjecao(jpa.getIdentificador(), jpa.getNome(), jpa.getCapacidade())).toList();
	}
}

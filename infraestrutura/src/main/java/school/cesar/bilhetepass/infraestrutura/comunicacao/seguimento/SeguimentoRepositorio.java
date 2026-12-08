package school.cesar.bilhetepass.infraestrutura.comunicacao.seguimento;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.Seguimento;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.SeguimentoIdentificador;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi.ISeguimentoRepositorio;

@Transactional
public class SeguimentoRepositorio extends AgregadoRepositorioAbstrato<SeguimentoIdentificador, Seguimento, Long, SeguimentoJpa>
		implements ISeguimentoRepositorio {
	private final ISeguimentoRepositorioJpa dados;

	public SeguimentoRepositorio(ISeguimentoRepositorioJpa dados) {
		super(dados, "Seguimento inexistente: %s");
		this.dados = dados;
	}

	@Override
	protected Long paraIdentificadorJpa(SeguimentoIdentificador id) {
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException e) {
			throw new AgregadoInexistenteExcecao("Identificador inválido: " + id);
		}
	}

	@Override
	public boolean existePorIdentificador(SeguimentoIdentificador id) {
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao e) {
			return false;
		}
	}

	@Override
	protected SeguimentoJpa paraJpa(Seguimento a) {
		var j = new SeguimentoJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.seguidor = a.seguidor();
		j.organizador = a.organizador();
		j.desde = a.desde();
		return j;
	}

	@Override
	protected Seguimento paraAgregado(SeguimentoJpa j) {
		return new Seguimento(Optional.of(new SeguimentoIdentificador(Objects.requireNonNull(j.id).toString())),
				j.seguidor, j.organizador, j.desde);
	}

	@Override
	public Optional<Seguimento> buscarPor(String seguidor, String organizador) {
		return dados.findBySeguidorAndOrganizador(seguidor, organizador).map(this::paraAgregado);
	}

	@Override
	public List<String> seguidoresDe(String organizador) {
		return dados.seguidores(organizador);
	}

	@Override
	public List<String> seguidosPor(String seguidor) {
		return dados.organizadoresSeguidos(seguidor);
	}
}

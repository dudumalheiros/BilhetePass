package school.cesar.bilhetepass.infraestrutura.comunicacao.comunicado;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoIdentificador;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IComunicadoRepositorio;

@Transactional
public class ComunicadoRepositorio extends AgregadoRepositorioAbstrato<ComunicadoIdentificador, Comunicado, Long, ComunicadoJpa>
		implements IComunicadoRepositorio {
	public ComunicadoRepositorio(IComunicadoRepositorioJpa dados) {
		super(dados, "Comunicado inexistente: %s");
	}

	@Override
	protected Long paraIdentificadorJpa(ComunicadoIdentificador id) {
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException e) {
			throw new AgregadoInexistenteExcecao("Identificador inválido: " + id);
		}
	}

	@Override
	public boolean existePorIdentificador(ComunicadoIdentificador id) {
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao e) {
			return false;
		}
	}

	@Override
	protected ComunicadoJpa paraJpa(Comunicado a) {
		var j = new ComunicadoJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.evento = a.evento();
		j.lote = a.lote().orElse(null);
		j.audiencia = a.audiencia().name();
		j.autor = a.autor();
		j.assunto = a.assunto();
		j.texto = a.texto();
		j.enviadoEm = a.enviadoEm();
		j.destinatarios = new ArrayList<>(a.destinatarios());
		j.opcoes = new ArrayList<>(a.opcoes());
		j.votos = new ArrayList<>(a.votos().stream().map(v -> new VotoJpa(v.usuario(), v.opcao())).toList());
		return j;
	}

	@Override
	protected Comunicado paraAgregado(ComunicadoJpa j) {
		return new Comunicado(Optional.of(new ComunicadoIdentificador(Objects.requireNonNull(j.id).toString())),
				j.evento, Optional.ofNullable(j.lote), Comunicado.Audiencia.valueOf(j.audiencia), j.autor, j.assunto,
				j.texto, new ArrayList<>(j.opcoes),
				new ArrayList<>(j.votos.stream().map(v -> new Comunicado.Voto(v.usuario, v.opcao)).toList()),
				new ArrayList<>(j.destinatarios), j.enviadoEm);
	}
}

package school.cesar.bilhetepass.aplicacao.comunicacao.comunicado;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoIdentificador;

public record ComunicadoProjecao(ComunicadoIdentificador identificador, String evento, @Nullable String lote,
		String audiencia, String autor, String assunto, String texto, int destinatarios, boolean enquete,
		Instant enviadoEm) implements IProjecao<Comunicado> {
	public ComunicadoProjecao(Long id, String evento, @Nullable String lote, String audiencia, String autor,
			String assunto, String texto, Integer destinatarios, Boolean enquete, Instant enviadoEm) {
		this(new ComunicadoIdentificador(id.toString()), evento, lote, audiencia, autor, assunto, texto,
				destinatarios, enquete, enviadoEm);
	}
}

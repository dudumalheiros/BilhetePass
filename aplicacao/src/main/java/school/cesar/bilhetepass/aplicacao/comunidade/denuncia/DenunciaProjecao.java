package school.cesar.bilhetepass.aplicacao.comunidade.denuncia;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.Denuncia;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;

public record DenunciaProjecao(DenunciaIdentificador identificador, String evento, Long publicacao, String texto, String denunciante, String motivo, Instant recebidaEm, @Nullable String decisao) implements IProjecao<Denuncia> {
	public DenunciaProjecao(Long id, String evento, Long publicacao, String texto, String denunciante, String motivo, Instant recebidaEm, @Nullable String decisao) {
		this(new DenunciaIdentificador(id.toString()), evento, publicacao, texto, denunciante, motivo, recebidaEm, decisao);
	}
}

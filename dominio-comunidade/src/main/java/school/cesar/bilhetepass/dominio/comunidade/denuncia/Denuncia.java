package school.cesar.bilhetepass.dominio.comunidade.denuncia;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.DecisaoModeracao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.PublicacaoIdentificador;

public record Denuncia(Optional<DenunciaIdentificador> identificador, PublicacaoIdentificador publicacao,
		String denunciante, String motivo, Instant recebidaEm, Optional<DecisaoModeracao.Acao> decisao) implements IAgregado<DenunciaIdentificador> {
	public Denuncia {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(publicacao);
		Validate.notBlank(denunciante, "Informe o denunciante");
		Validate.notBlank(motivo, "Informe o motivo");
		Objects.requireNonNull(recebidaEm);
		Objects.requireNonNull(decisao);
	}

	public Denuncia decidir(DecisaoModeracao.Acao acao) {
		if (acao == DecisaoModeracao.Acao.RESTAURAR) {
			Validate.validState(decisao.equals(Optional.of(DecisaoModeracao.Acao.OCULTAR)), "A denúncia não ocultou a publicação");
		} else {
			Validate.validState(decisao.isEmpty(), "Denúncia já analisada");
		}
		return new Denuncia(identificador, publicacao, denunciante, motivo, recebidaEm, Optional.of(acao));
	}

	@Override
	public Optional<DenunciaIdentificador> getIdentificador() {
		return identificador;
	}
}

package school.cesar.bilhetepass.aplicacao.comunidade.publicacao;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import org.jspecify.annotations.Nullable;

import school.cesar.bilhetepass.dominio.comunidade.publicacao.Publicacao;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.PublicacaoIdentificador;

public record PublicacaoProjecao(PublicacaoIdentificador identificador, String evento, String autor, String tipo, String texto, @Nullable Long respostaA, @Nullable Integer nota, boolean oficial) implements IProjecao<Publicacao> {
	public PublicacaoProjecao(Long id, String evento, String autor, String tipo, String texto, @Nullable Long respostaA, @Nullable Integer nota, boolean oficial) {
		this(new PublicacaoIdentificador(id.toString()), evento, autor, tipo, texto, respostaA, nota, oficial);
	}
}

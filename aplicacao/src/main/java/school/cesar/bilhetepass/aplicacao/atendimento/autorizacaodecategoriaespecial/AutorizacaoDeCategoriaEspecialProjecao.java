package school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecial;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoIdentificador;

public record AutorizacaoDeCategoriaEspecialProjecao(AutorizacaoIdentificador identificador, String evento, String comprador, String categoria, String situacao, @Nullable Instant inicio, @Nullable Instant vencimento) implements IProjecao<AutorizacaoDeCategoriaEspecial> {
	public AutorizacaoDeCategoriaEspecialProjecao(Long id, String evento, String comprador, String categoria, String situacao, @Nullable Instant inicio, @Nullable Instant vencimento) {
		this(new AutorizacaoIdentificador(id.toString()), evento, comprador, categoria, situacao, inicio, vencimento);
	}
}

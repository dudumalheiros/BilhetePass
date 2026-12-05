package school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;

public record AutorizacaoDeCategoriaEspecial(Optional<AutorizacaoIdentificador> identificador, EventoIdentificador evento,
		String comprador, String categoria, String referenciaComprovante, Optional<Decisao> decisao) implements IAgregado<AutorizacaoIdentificador> {
	public AutorizacaoDeCategoriaEspecial {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(evento);
		Validate.notBlank(comprador, "Informe o comprador");
		Validate.notBlank(categoria, "Informe a categoria");
		Validate.notBlank(referenciaComprovante, "Informe o comprovante");
		Objects.requireNonNull(decisao);
	}

	public record Vigencia(Instant inicio, Instant vencimento) {
		public Vigencia {
			Validate.isTrue(inicio.isBefore(vencimento), "Período de autorização inválido");
		}

		public boolean contem(Instant instante) {
			return !instante.isBefore(inicio) && instante.isBefore(vencimento);
		}
	}

	public record Decisao(String responsavel, Instant instante, Optional<Vigencia> vigencia, Optional<String> motivoRecusa) {
		public Decisao {
			Validate.notBlank(responsavel, "Informe o responsável");
			Objects.requireNonNull(instante);
			Validate.isTrue(vigencia.isPresent() != motivoRecusa.isPresent(), "Informe aprovação ou recusa");
			motivoRecusa.ifPresent(m -> Validate.notBlank(m, "Informe o motivo da recusa"));
		}
	}

	public boolean vigente(Instant instante) {
		return decisao.flatMap(Decisao::vigencia).filter(v -> v.contem(instante)).isPresent();
	}

	public AutorizacaoDeCategoriaEspecial decidir(Decisao novaDecisao) {
		Validate.validState(decisao.isEmpty(), "A comprovação já foi decidida");
		return new AutorizacaoDeCategoriaEspecial(identificador, evento, comprador, categoria, referenciaComprovante,
				Optional.of(novaDecisao));
	}

	@Override
	public Optional<AutorizacaoIdentificador> getIdentificador() {
		return identificador;
	}
}

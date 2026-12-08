package school.cesar.bilhetepass.dominio.comunicacao.seguimento;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public record Seguimento(Optional<SeguimentoIdentificador> identificador, String seguidor, String organizador,
		Instant desde) implements IAgregado<SeguimentoIdentificador> {
	public Seguimento {
		Objects.requireNonNull(identificador);
		Validate.notBlank(seguidor, "Informe o seguidor");
		Validate.notBlank(organizador, "Informe o organizador");
		Validate.isTrue(!seguidor.equals(organizador), "Não é possível seguir a si mesmo");
		Objects.requireNonNull(desde);
	}

	@Override
	public Optional<SeguimentoIdentificador> getIdentificador() {
		return identificador;
	}
}

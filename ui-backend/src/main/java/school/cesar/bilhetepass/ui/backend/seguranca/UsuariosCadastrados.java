package school.cesar.bilhetepass.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

/** Logins das contas cadastradas, oferecidos como titulares de cortesias. */
public record UsuariosCadastrados(List<String> logins) {
	public UsuariosCadastrados {
		logins = List.copyOf(Objects.requireNonNull(logins));
	}
}

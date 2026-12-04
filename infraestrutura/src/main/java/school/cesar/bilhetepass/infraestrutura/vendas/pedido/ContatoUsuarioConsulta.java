package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;

/**
 * Os usuários do ambiente de demonstração não possuem e-mail cadastrado, então o
 * e-mail é derivado do login: {@code <login>@<domínio>}. Em produção, esta
 * consulta leria o e-mail do provedor de identidade.
 */
@Component
public class ContatoUsuarioConsulta implements IContatoUsuarioConsulta {
	private final String dominio;

	public ContatoUsuarioConsulta(@Value("${bilhetepass.usuarios.dominio-email:exemplo.com}") String dominio) {
		this.dominio = Objects.requireNonNull(dominio);
	}

	@Override
	public Optional<Email> buscarEmail(String usuario) {
		Objects.requireNonNull(usuario);

		if (!usuario.matches("[A-Za-z0-9._-]+")) {
			return Optional.empty();
		}
		return Optional.of(new Email(usuario + "@" + dominio));
	}
}

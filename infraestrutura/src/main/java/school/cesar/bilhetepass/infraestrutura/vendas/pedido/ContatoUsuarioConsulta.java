package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;

/**
 * Os usuários do ambiente de demonstração não possuem e-mail cadastrado, então o
 * e-mail é derivado do login: {@code <login>@<domínio>}. Em produção, esta
 * consulta leria o e-mail do provedor de identidade. Quando a aplicação possui um
 * cadastro de usuários, um login que não existe nele não tem e-mail: assim, um
 * ingresso, como uma cortesia, nunca é emitido para uma conta inexistente.
 */
@Component
public class ContatoUsuarioConsulta implements IContatoUsuarioConsulta {
	private final String dominio;
	private final @Nullable UserDetailsService usuarios;

	@Autowired
	public ContatoUsuarioConsulta(@Value("${bilhetepass.usuarios.dominio-email:exemplo.com}") String dominio,
			ObjectProvider<UserDetailsService> usuarios) {
		this.dominio = Objects.requireNonNull(dominio);
		this.usuarios = usuarios.getIfAvailable();
	}

	/** Sem cadastro de usuários: aceita qualquer login de formato válido. */
	public ContatoUsuarioConsulta(String dominio) {
		this.dominio = Objects.requireNonNull(dominio);
		this.usuarios = null;
	}

	@Override
	public Optional<Email> buscarEmail(String usuario) {
		Objects.requireNonNull(usuario);

		if (!usuario.matches("[A-Za-z0-9._-]+") || !existe(usuario)) {
			return Optional.empty();
		}
		return Optional.of(new Email(usuario + "@" + dominio));
	}

	private boolean existe(String usuario) {
		if (usuarios == null) {
			return true;
		}
		try {
			usuarios.loadUserByUsername(usuario);
			return true;
		} catch (UsernameNotFoundException e) {
			return false;
		}
	}
}

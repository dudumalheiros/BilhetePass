package school.cesar.bilhetepass.ui.backend.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import school.cesar.bilhetepass.dominio.Autorizacao;

import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		autorizacao.requestMatchers(org.springframework.http.HttpMethod.GET,
				"/backend/comunidade/publicacao/eventos", "/backend/comunidade/publicacao/pesquisa", "/backend/comunidade/publicacao/evento/*/media",
				"/backend/eventos/programacao-do-evento/*/publicada").permitAll();
		autorizacao.requestMatchers(BACKEND).authenticated();
	}

	private static java.util.List<org.springframework.security.core.userdetails.UserDetails> contas(
			PasswordEncoder codificadorSenha) {
		var administrador = User.withUsername("a").password(codificadorSenha.encode("a"))
				.authorities(Autorizacao.ADMINISTRADOR.name()).build();

		var financeiro = User.withUsername("f").password(codificadorSenha.encode("f"))
				.authorities(Autorizacao.ADMINISTRADOR.name()).build();

		var usuario = User.withUsername("u").password(codificadorSenha.encode("u"))
				.authorities(Autorizacao.USUARIO.name()).build();

		var outroUsuario = User.withUsername("m").password(codificadorSenha.encode("m"))
				.authorities(Autorizacao.USUARIO.name()).build();

		return java.util.List.of(administrador, financeiro, usuario, outroUsuario);
	}

	@Bean
	UserDetailsService usuarios(PasswordEncoder codificadorSenha) {
		return new InMemoryUserDetailsManager(contas(codificadorSenha));
	}

	@Bean
	UsuariosCadastrados usuariosCadastrados(PasswordEncoder codificadorSenha) {
		return new UsuariosCadastrados(contas(codificadorSenha).stream()
				.map(org.springframework.security.core.userdetails.UserDetails::getUsername).toList());
	}
}

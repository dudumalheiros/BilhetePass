package school.cesar.bilhetepass.dominio.vendas.pedido.spi;

import java.util.Optional;

import school.cesar.bilhetepass.dominio.vendas.pedido.Email;

/**
 * Consulta ao e-mail de um usuário, usada para reconhecer o titular de um
 * ingresso, que é identificado por e-mail.
 */
public interface IContatoUsuarioConsulta {
	Optional<Email> buscarEmail(String usuario);
}

package school.cesar.bilhetepass.ui.backend.vendas.sistema;

import java.util.List;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;

/**
 * Identidade do próprio sistema, usada nas operações automáticas que não partem
 * de um usuário: retorno do gateway de pagamento e expiração de reservas e de
 * ofertas. Não é um bean para que nunca seja injetada no lugar da segurança do
 * usuário autenticado.
 */
final class SegurancaSistema implements ISegurancaServico {
	static final String USUARIO = "sistema";

	@Override
	public String getUsuario() {
		return USUARIO;
	}

	@Override
	public List<String> getAutorizacoes() {
		return List.of(Autorizacao.ADMINISTRADOR.name());
	}
}

package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Titular implements IObjetoValor {
	private final String nome;
	private final Email contato;

	public Titular(String nome, Email contato) {
		this.nome = Validate.notBlank(nome, "Nome do titular em branco");
		this.contato = Objects.requireNonNull(contato);
	}

	public String getNome() {
		return nome;
	}

	public Email getContato() {
		return contato;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Titular) objeto;
		return nome.equals(outro.nome) && contato.equals(outro.contato);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, contato);
	}
}

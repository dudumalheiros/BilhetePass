package school.cesar.bilhetepass.dominio.eventos.evento;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IEntidade;
import school.cesar.bilhetepass.dominio.Dinheiro;

public final class Lote implements IEntidade<LoteIdentificador> {
	private final LoteIdentificador identificador;
	private final String nome;
	private final int quantidade;
	private final Dinheiro preco;
	private final Periodo vigencia;

	public Lote(LoteIdentificador identificador, String nome, int quantidade, Dinheiro preco, Periodo vigencia) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Validate.notBlank(nome, "Nome do lote em branco");
		this.quantidade = quantidade;
		this.preco = Objects.requireNonNull(preco);
		this.vigencia = Objects.requireNonNull(vigencia);

		Validate.isTrue(quantidade > 0, "A quantidade do lote deve ser positiva");
	}

	public boolean valido(LocalDateTime agora) {
		Objects.requireNonNull(agora);

		return !vigencia.getFim().isBefore(agora);
	}

	@Override
	public Optional<LoteIdentificador> getIdentificador() {
		return Optional.of(identificador);
	}

	public String getNome() {
		return nome;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Dinheiro getPreco() {
		return preco;
	}

	public Periodo getVigencia() {
		return vigencia;
	}
}

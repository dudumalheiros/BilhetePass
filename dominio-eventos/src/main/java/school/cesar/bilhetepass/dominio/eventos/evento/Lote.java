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
	private final String codigoTipo;
	private final boolean encerrado;
	private final int quantidade;
	private final Dinheiro preco;
	private final Periodo vigencia;

	public Lote(LoteIdentificador identificador, String nome, int quantidade, Dinheiro preco, Periodo vigencia) {
		this(identificador, nome, quantidade, preco, vigencia, "GERAL", false);
	}

	public static Lote doTipo(String codigoTipo, LoteIdentificador identificador, String nome, int quantidade,
			Dinheiro preco, Periodo vigencia) {
		return new Lote(identificador, nome, quantidade, preco, vigencia, codigoTipo, false);
	}

	public static Lote reconstituir(LoteIdentificador identificador, String nome, int quantidade, Dinheiro preco, Periodo vigencia,
			String codigoTipo, boolean encerrado) {
		return new Lote(identificador, nome, quantidade, preco, vigencia, codigoTipo, encerrado);
	}

	private Lote(LoteIdentificador identificador, String nome, int quantidade, Dinheiro preco, Periodo vigencia,
			String codigoTipo, boolean encerrado) {
		this.codigoTipo = Validate.notBlank(codigoTipo, "Informe o tipo de ingresso");
		this.encerrado = encerrado;
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Validate.notBlank(nome, "Nome do lote em branco");
		this.quantidade = quantidade;
		this.preco = Objects.requireNonNull(preco);
		this.vigencia = Objects.requireNonNull(vigencia);

		Validate.isTrue(quantidade >= 0, "A quantidade do lote não pode ser negativa");
	}

	public boolean valido(LocalDateTime agora) {
		Objects.requireNonNull(agora);

		return !encerrado && quantidade > 0 && !vigencia.getFim().isBefore(agora);
	}

	@Override
	public Optional<LoteIdentificador> getIdentificador() {
		return Optional.of(identificador);
	}

	public String getCodigoTipo() {
		return codigoTipo;
	}

	public boolean isEncerrado() {
		return encerrado;
	}

	Lote encerrar() {
		return new Lote(identificador, nome, quantidade, preco, vigencia, codigoTipo, true);
	}

	Lote comQuantidade(int novaQuantidade) {
		return new Lote(identificador, nome, novaQuantidade, preco, vigencia, codigoTipo, encerrado);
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

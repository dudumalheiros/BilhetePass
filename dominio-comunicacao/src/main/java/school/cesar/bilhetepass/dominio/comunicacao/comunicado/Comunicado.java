package school.cesar.bilhetepass.dominio.comunicacao.comunicado;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public record Comunicado(Optional<ComunicadoIdentificador> identificador, String evento, Optional<String> lote,
		Audiencia audiencia, String autor, String assunto, String texto, List<String> opcoes, List<Voto> votos,
		List<String> destinatarios, Instant enviadoEm) implements IAgregado<ComunicadoIdentificador> {

	public static final int MINIMO_OPCOES = 2;
	public static final int MAXIMO_OPCOES = 5;

	public enum Audiencia {
		LOTE, SEGUIDORES
	}

	public record Voto(String usuario, int opcao) {
	}

	public Comunicado {
		Objects.requireNonNull(identificador);
		Validate.notBlank(evento, "Informe o evento");
		Objects.requireNonNull(lote);
		Objects.requireNonNull(audiencia);
		Validate.notBlank(autor, "Informe o autor");
		Validate.notBlank(assunto, "Informe o assunto");
		Validate.notBlank(texto, "Informe o texto");
		Objects.requireNonNull(enviadoEm);
		opcoes = List.copyOf(opcoes);
		votos = List.copyOf(votos);
		destinatarios = List.copyOf(destinatarios);
		Validate.isTrue((audiencia == Audiencia.LOTE) == lote.isPresent(), "Somente o comunicado por lote informa o lote");
		Validate.isTrue(opcoes.isEmpty() || (opcoes.size() >= MINIMO_OPCOES && opcoes.size() <= MAXIMO_OPCOES),
				"A enquete deve ter de 2 a 5 opções");
		Validate.isTrue(opcoes.stream().allMatch(o -> !o.isBlank()), "Opção de enquete em branco");
		Validate.isTrue(opcoes.stream().distinct().count() == opcoes.size(), "Opções repetidas na enquete");
		Validate.isTrue(!destinatarios.isEmpty(), "O comunicado não possui destinatários");
	}

	public boolean temEnquete() {
		return !opcoes.isEmpty();
	}

	public boolean destinadoA(String usuario) {
		return destinatarios.contains(usuario);
	}

	public Comunicado votar(String usuario, int opcao) {
		Validate.validState(temEnquete(), "O comunicado não possui enquete");
		Validate.validState(destinadoA(usuario), "Somente os destinatários podem votar");
		Validate.validState(votos.stream().noneMatch(v -> v.usuario().equals(usuario)), "Voto já registrado");
		Validate.isTrue(opcao >= 0 && opcao < opcoes.size(), "Opção inexistente");
		var novos = new ArrayList<>(votos);
		novos.add(new Voto(usuario, opcao));
		return new Comunicado(identificador, evento, lote, audiencia, autor, assunto, texto, opcoes, novos,
				destinatarios, enviadoEm);
	}

	public List<Integer> apuracao() {
		var contagem = new ArrayList<Integer>();
		for (int i = 0; i < opcoes.size(); i++) {
			final int opcao = i;
			contagem.add((int) votos.stream().filter(v -> v.opcao() == opcao).count());
		}
		return contagem;
	}

	public Optional<Integer> votoDe(String usuario) {
		return votos.stream().filter(v -> v.usuario().equals(usuario)).map(Voto::opcao).findFirst();
	}

	@Override
	public Optional<ComunicadoIdentificador> getIdentificador() {
		return identificador;
	}
}

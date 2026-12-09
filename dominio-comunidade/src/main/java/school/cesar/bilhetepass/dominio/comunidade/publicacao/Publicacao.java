package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;

public record Publicacao(Optional<PublicacaoIdentificador> identificador, EventoIdentificador evento, String autor,
		Tipo tipo, String texto, Optional<PublicacaoIdentificador> respostaA, Optional<Integer> nota,
		boolean oficial, boolean presencaRevertida, List<DecisaoModeracao> historico, boolean apagada) implements IAgregado<PublicacaoIdentificador> {
	public enum Tipo { PERGUNTA, COMENTARIO, RESPOSTA, AVALIACAO }

	public Publicacao(Optional<PublicacaoIdentificador> identificador, EventoIdentificador evento, String autor,
			Tipo tipo, String texto, Optional<PublicacaoIdentificador> respostaA, Optional<Integer> nota,
			boolean oficial, boolean presencaRevertida, List<DecisaoModeracao> historico) {
		this(identificador, evento, autor, tipo, texto, respostaA, nota, oficial, presencaRevertida, historico, false);
	}

	public boolean perguntaDe(String usuario) {
		return tipo == Tipo.PERGUNTA && autor.equals(usuario);
	}

	public Publicacao {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(evento);
		Validate.notBlank(autor, "Informe o autor");
		Validate.notBlank(texto, "Informe o texto");
		Objects.requireNonNull(tipo);
		Validate.isTrue(respostaA.isPresent() == (tipo == Tipo.RESPOSTA), "Vínculo de resposta inválido");
		Validate.isTrue(nota.isPresent() == (tipo == Tipo.AVALIACAO), "Nota incompatível com a publicação");
		Validate.isTrue(!oficial || tipo == Tipo.RESPOSTA, "Somente respostas podem ser oficiais");
		Validate.isTrue(!presencaRevertida || tipo == Tipo.AVALIACAO, "Somente avaliações exigem presença");
		historico = List.copyOf(historico);
	}

	public boolean visivel() {
		if (apagada || presencaRevertida) {
			return false;
		}
		return historico.stream().filter(d -> d.acao() != DecisaoModeracao.Acao.MANTER)
				.reduce((anterior, ultima) -> ultima)
				.map(d -> d.acao() == DecisaoModeracao.Acao.RESTAURAR).orElse(true);
	}

	public Publicacao editar(String usuario, String novoTexto, Optional<Integer> novaNota) {
		Validate.validState(!apagada, "Pergunta apagada");
		Validate.validState(autor.equals(usuario), "Somente o autor pode editar a publicação");
		return new Publicacao(identificador, evento, autor, tipo, novoTexto, respostaA, novaNota, oficial,
				presencaRevertida, historico);
	}

	public Publicacao moderar(DecisaoModeracao decisao) {
		if (decisao.acao() == DecisaoModeracao.Acao.RESTAURAR) {
			Validate.validState(!apagada && !visivel() && !presencaRevertida, "Publicação indisponível para restauração");
		}
		var decisoes = new ArrayList<>(historico);
		decisoes.add(decisao);
		return new Publicacao(identificador, evento, autor, tipo, texto, respostaA, nota, oficial, presencaRevertida, decisoes, apagada);
	}

	public Publicacao retirarPorReversaoDeCheckin() {
		return new Publicacao(identificador, evento, autor, tipo, texto, respostaA, nota, oficial, true, historico);
	}

	public static OptionalDouble mediaPublica(EventoIdentificador evento, Collection<Publicacao> publicacoes) {
		Objects.requireNonNull(evento);
		return publicacoes.stream()
				.filter(p -> p.evento().equals(evento) && p.tipo() == Tipo.AVALIACAO && p.visivel())
				.mapToInt(p -> p.nota().orElseThrow())
				.average();
	}

	@Override
	public Optional<PublicacaoIdentificador> getIdentificador() {
		return identificador;
	}
}

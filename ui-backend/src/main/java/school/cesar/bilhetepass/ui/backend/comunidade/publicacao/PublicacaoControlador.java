package school.cesar.bilhetepass.ui.backend.comunidade.publicacao;

import java.util.Optional;
import org.springframework.web.bind.annotation.*;
import dev.sauloaraujo.d5.framework.ui.*;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.spi.IPublicacaoAplicacaoRepositorio;

@RestController
@RequestMapping(Backend.PREFIXO + "comunidade/publicacao")
public class PublicacaoControlador extends AgregadoControladorAbstrato<PublicacaoIdentificador, Publicacao,
		AgregadoAutorizacoes<Publicacao>, PublicacaoProjecao, PublicacaoConsulta> {
	private final PublicacaoServico servico;
	private final IPublicacaoAplicacaoRepositorio consultas;

	public PublicacaoControlador(PublicacaoServico servico, PublicacaoAplicacaoServico aplicacao, IPublicacaoAplicacaoRepositorio consultas) {
		super(servico, aplicacao);
		this.servico = servico;
		this.consultas = consultas;
	}

	@GetMapping("eventos")
	public java.util.List<IPublicacaoAplicacaoRepositorio.EventoDisponivel> eventos() {
		return consultas.eventosDisponiveis();
	}

	public record Participacao(boolean equipe, boolean compareceu, boolean organizador, boolean encerrado) {}

	@GetMapping("evento/{evento}/participacao")
	public Participacao participacao(@PathVariable EventoIdentificador evento) {
		consultas.exigirEventoDisponivel(evento.toString());
		return new Participacao(servico.integraEquipe(evento), servico.compareceu(evento), servico.organizador(),
				servico.encerrado(evento));
	}

	public record Mensagem(String texto) {}

	public record Resposta(String texto, boolean oficial) {}

	public record Avaliacao(int nota, String comentario) {}

	public record MinhaAvaliacao(PublicacaoIdentificador identificador, int nota, String comentario, boolean visivel) {}

	@GetMapping("evento/{evento}/minha-avaliacao")
	public Optional<MinhaAvaliacao> minhaAvaliacao(@PathVariable EventoIdentificador evento) {
		consultas.exigirEventoDisponivel(evento.toString());
		return servico.minhaAvaliacao(evento).map(p -> new MinhaAvaliacao(p.identificador().orElseThrow(),
				p.nota().orElseThrow(), p.texto(), p.visivel()));
	}

	public record Media(Optional<Double> media) {}

	@PostMapping("evento/{evento}/perguntar")
	public PublicacaoIdentificador perguntar(@PathVariable EventoIdentificador evento, @RequestBody Mensagem r) {
		consultas.exigirEventoDisponivel(evento.toString());
		return servico.perguntar(evento, r.texto()).getIdentificador().orElseThrow();
	}

	@PostMapping("evento/{evento}/comentar")
	public PublicacaoIdentificador comentar(@PathVariable EventoIdentificador evento, @RequestBody Mensagem r) {
		consultas.exigirEventoDisponivel(evento.toString());
		return servico.comentar(evento, r.texto()).getIdentificador().orElseThrow();
	}

	@PostMapping("evento/{evento}/avaliar")
	public PublicacaoIdentificador avaliar(@PathVariable EventoIdentificador evento, @RequestBody Avaliacao r) {
		consultas.exigirEventoDisponivel(evento.toString());
		return servico.avaliar(evento, r.nota(), r.comentario()).getIdentificador().orElseThrow();
	}

	@PostMapping("{id}/responder")
	public PublicacaoIdentificador responder(@PathVariable PublicacaoIdentificador id, @RequestBody Resposta r) {
		return servico.responder(id, r.texto(), r.oficial()).getIdentificador().orElseThrow();
	}

	public record Moderacao(String motivo) {}

	public record AvaliacaoOculta(PublicacaoIdentificador identificador, String autor, int nota, String comentario) {}

	@PostMapping("{id}/ocultar-avaliacao")
	public void ocultarAvaliacao(@PathVariable PublicacaoIdentificador id, @RequestBody Moderacao r) {
		servico.moderarAvaliacao(id, DecisaoModeracao.Acao.OCULTAR, r.motivo());
	}

	@PostMapping("{id}/restaurar-avaliacao")
	public void restaurarAvaliacao(@PathVariable PublicacaoIdentificador id, @RequestBody Moderacao r) {
		servico.moderarAvaliacao(id, DecisaoModeracao.Acao.RESTAURAR, r.motivo());
	}

	@GetMapping("evento/{evento}/avaliacoes-ocultas")
	public java.util.List<AvaliacaoOculta> avaliacoesOcultas(@PathVariable EventoIdentificador evento) {
		consultas.exigirEventoDisponivel(evento.toString());
		return servico.avaliacoesOcultas(evento).stream().map(p -> new AvaliacaoOculta(p.identificador().orElseThrow(),
				p.autor(), p.nota().orElseThrow(), p.texto())).toList();
	}

	@PostMapping("{id}/apagar")
	public void apagar(@PathVariable PublicacaoIdentificador id) {
		servico.apagar(id);
	}

	@PostMapping("{id}/editar")
	public void editar(@PathVariable PublicacaoIdentificador id, @RequestBody Mensagem r) {
		servico.editar(id, r.texto());
	}

	@PostMapping("{id}/revisar-avaliacao")
	public void revisarAvaliacao(@PathVariable PublicacaoIdentificador id, @RequestBody Avaliacao r) {
		servico.revisarAvaliacao(id, r.nota(), r.comentario());
	}

	@GetMapping("evento/{evento}/media")
	public Media media(@PathVariable EventoIdentificador evento) {
		consultas.exigirEventoDisponivel(evento.toString());
		return new Media(consultas.media(evento.toString()));
	}

	@Override
	protected IAgregadoRecurso<Publicacao, AgregadoAutorizacoes<Publicacao>> alteracao(
			Publicacao publicacao, AgregadoAutorizacoes<Publicacao> autorizacoes) {
		var detalhe = new Publicacao(publicacao.identificador(), publicacao.evento(), publicacao.autor(),
				publicacao.tipo(), publicacao.texto(), publicacao.respostaA(), publicacao.nota(), publicacao.oficial(),
				publicacao.presencaRevertida(), java.util.List.of());
		return new AgregadoRecurso<>(detalhe, autorizacoes);
	}
}

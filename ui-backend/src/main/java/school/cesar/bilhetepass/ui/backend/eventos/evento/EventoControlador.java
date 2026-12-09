package school.cesar.bilhetepass.ui.backend.eventos.evento;

import java.util.List;
import school.cesar.bilhetepass.dominio.eventos.evento.*;
import school.cesar.bilhetepass.dominio.Dinheiro;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.LocalProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.spi.ILocalAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "eventos/evento")
public class EventoControlador extends
		AgregadoControladorAbstrato<EventoIdentificador, Evento, EventoAutorizacoes, EventoProjecao, EventoConsulta> {
	private final EventoServico servico;
	private final OfertaDeIngressosServico oferta;
	private final ILocalAplicacaoRepositorio locais;
	private final school.cesar.bilhetepass.ui.backend.seguranca.UsuariosCadastrados usuarios;
	private final dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico seguranca;

	public EventoControlador(EventoServico servico, EventoAplicacaoServico servicoAplicacao,
			ILocalAplicacaoRepositorio locais, OfertaDeIngressosServico oferta,
			school.cesar.bilhetepass.ui.backend.seguranca.UsuariosCadastrados usuarios,
			dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico seguranca) {
		super(servico, servicoAplicacao);

		this.seguranca = Objects.requireNonNull(seguranca);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.oferta = Objects.requireNonNull(oferta);
		this.servico = Objects.requireNonNull(servico);
		this.locais = Objects.requireNonNull(locais);
	}

	@GetMapping("locais")
	public List<LocalProjecao> locais() {
		return locais.listar();
	}

	@PostMapping("{identificador}/publicar")
	public void publicar(@PathVariable EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.publicar(identificador);
	}

	@PostMapping("{identificador}/reagendar")
	public void reagendar(@PathVariable EventoIdentificador identificador,
			@RequestBody ReagendamentoRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.reagendar(identificador, recurso.novoInicio(), recurso.novoTermino());
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.cancelar(identificador);
	}

	@Override
	public void alterar(@PathVariable EventoIdentificador identificador, @RequestBody Evento recebido) {
		org.apache.commons.lang3.Validate.isTrue(recebido.getIdentificador().orElseThrow().equals(identificador),
				"O identificador do caminho difere do identificador do evento");
		var atual = servico.buscar(identificador);
		var rascunho = atual.getSituacao() == SituacaoEvento.RASCUNHO;
		var lotes = rascunho ? recebido.getLotes() : atual.getLotes();
		var tipos = new java.util.ArrayList<>(atual.getTipos());
		lotes.stream().map(Lote::getCodigoTipo).distinct()
				.filter(codigo -> tipos.stream().noneMatch(tipo -> tipo.codigo().equals(codigo)))
				.forEach(codigo -> tipos.add(new TipoIngresso(codigo, codigo)));
		var metadados = Evento.reconstituir(identificador, recebido.getNome(), recebido.getDescricao(),
				recebido.getCategoria(), recebido.getClassificacaoEtaria(), recebido.getLocal(),
				recebido.getInicio(), recebido.getTermino(), java.util.Optional.of(recebido.getSituacao()),
				java.util.Optional.of(lotes), java.util.Optional.of(atual.getCupons()), tipos,
				atual.getCotaCortesias(), atual.getCortesiasEmitidas());
		super.alterar(identificador, metadados);
	}

	public record LoteRecurso(String codigoTipo, LoteIdentificador identificador, String nome,
			int quantidade, Dinheiro preco, Periodo vigencia) {
		Lote lote() {
			return Lote.doTipo(codigoTipo, identificador, nome, quantidade, preco, vigencia);
		}
	}
	/** Datas opcionais da campanha: a ausente acompanha o período de vendas do evento. */
	public record VigenciaInformada(java.util.Optional<java.time.LocalDateTime> inicio,
			java.util.Optional<java.time.LocalDateTime> fim) {}

	public record Campanha(CupomCodigo codigo, TipoDesconto tipoDesconto,
			java.util.Optional<Dinheiro> valorDesconto, java.util.Optional<java.math.BigDecimal> percentualDesconto,
			int limiteDeUsos, java.util.Optional<VigenciaInformada> vigencia) {
		Cupom cupom(Periodo vigenciaEfetiva) {
			return new Cupom(codigo, tipoDesconto, valorDesconto, percentualDesconto, limiteDeUsos,
					java.util.Optional.empty(), vigenciaEfetiva);
		}
	}

	private Cupom cupom(EventoIdentificador id, Campanha r) {
		var informada = r.vigencia();
		var vigencia = oferta.vigenciaDeCampanha(id, informada.flatMap(VigenciaInformada::inicio),
				informada.flatMap(VigenciaInformada::fim));
		return r.cupom(vigencia);
	}

	public record Redistribuicao(LoteIdentificador origem, LoteIdentificador destino, int quantidade) {}
	public record Cota(int quantidade) {}
	public record Cortesia(String titular) {}

	@GetMapping("{id}/oferta")
	public Evento consultarOferta(@PathVariable EventoIdentificador id) {
		return oferta.consultar(id);
	}

	@PostMapping("{id}/oferta/tipos/cadastrar")
	public void cadastrarTipo(@PathVariable EventoIdentificador id, @RequestBody TipoIngresso r) {
		oferta.cadastrarTipo(id, r);
	}

	@PostMapping("{id}/oferta/tipos/alterar")
	public void alterarTipo(@PathVariable EventoIdentificador id, @RequestBody TipoIngresso r) {
		oferta.alterarTipo(id, r);
	}

	@PostMapping("{id}/oferta/tipos/{codigo}/excluir")
	public void excluirTipo(@PathVariable EventoIdentificador id, @PathVariable String codigo) {
		oferta.excluirTipo(id, codigo);
	}

	@PostMapping("{id}/oferta/lotes/cadastrar")
	public void cadastrarLote(@PathVariable EventoIdentificador id, @RequestBody LoteRecurso r) {
		oferta.cadastrarLote(id, r.lote());
	}

	@PostMapping("{id}/oferta/lotes/alterar")
	public void alterarLote(@PathVariable EventoIdentificador id, @RequestBody LoteRecurso r) {
		oferta.alterarLote(id, r.lote());
	}

	@PostMapping("{id}/oferta/lotes/{lote}/encerrar")
	public void encerrarLote(@PathVariable EventoIdentificador id, @PathVariable LoteIdentificador lote) {
		oferta.encerrarLote(id, lote);
	}

	@PostMapping("{id}/oferta/lotes/{lote}/excluir")
	public void excluirLote(@PathVariable EventoIdentificador id, @PathVariable LoteIdentificador lote) {
		oferta.excluirLote(id, lote);
	}

	@PostMapping("{id}/oferta/lotes/redistribuir")
	public void redistribuir(@PathVariable EventoIdentificador id, @RequestBody Redistribuicao r) {
		oferta.redistribuir(id, r.origem(), r.destino(), r.quantidade());
	}

	@PostMapping("{id}/oferta/campanhas/cadastrar")
	public void cadastrarCampanha(@PathVariable EventoIdentificador id, @RequestBody Campanha r) {
		oferta.cadastrarCampanha(id, cupom(id, r));
	}

	@PostMapping("{id}/oferta/campanhas/alterar")
	public void alterarCampanha(@PathVariable EventoIdentificador id, @RequestBody Campanha r) {
		oferta.alterarCampanha(id, cupom(id, r));
	}

	@PostMapping("{id}/oferta/campanhas/{codigo}/desativar")
	public void desativarCampanha(@PathVariable EventoIdentificador id, @PathVariable CupomCodigo codigo) {
		oferta.desativarCampanha(id, codigo);
	}

	@PostMapping("{id}/oferta/cortesias/cota")
	public void definirCota(@PathVariable EventoIdentificador id, @RequestBody Cota r) {
		oferta.definirCota(id, r.quantidade());
	}

	/**
	 * Logins que podem receber uma cortesia: as contas cadastradas, menos a do
	 * próprio organizador. Restrito ao organizador responsável pelo evento.
	 */
	@GetMapping("{id}/oferta/cortesias/titulares")
	public List<String> titularesDeCortesia(@PathVariable EventoIdentificador id) {
		oferta.consultar(id);
		var organizador = seguranca.getUsuario();
		return usuarios.logins().stream().filter(login -> !login.equalsIgnoreCase(organizador)).toList();
	}

	@PostMapping("{id}/oferta/cortesias/emitir")
	public void emitirCortesia(@PathVariable EventoIdentificador id, @RequestBody Cortesia r) {
		oferta.emitirCortesia(id, r.titular());
	}
}

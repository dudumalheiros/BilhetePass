package school.cesar.bilhetepass.ui.backend.seguranca;

import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialServico;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.PublicacaoServico;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaServico;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoServico;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoServico;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseServico;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaServico;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorServico;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoServico;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private final AutorizacaoDeCategoriaEspecialServico autorizacaoDeCategoriaEspecial;
	private final PublicacaoServico publicacao;
	private final DenunciaServico denuncia;
	private final ComunicadoServico comunicado;
	private final RepasseServico repasse;
	private final LocacaoServico locacao;
	private final ModeloDeRespostaServico modeloDeResposta;
	private final PatrocinadorServico patrocinador;
	private final EventoServico eventoServico;
	private final ChamadoServico chamadoServico;
	private final PedidoServico pedidoServico;
	private final FilaEsperaServico filaEsperaServico;

	public AutenticacaoControlador(ISegurancaServico segurancaServico, EventoServico eventoServico,
			ChamadoServico chamadoServico, PedidoServico pedidoServico, FilaEsperaServico filaEsperaServico,
			AutorizacaoDeCategoriaEspecialServico autorizacaoDeCategoriaEspecial,
			PublicacaoServico publicacao,
			DenunciaServico denuncia,
			ComunicadoServico comunicado,
			RepasseServico repasse,
			LocacaoServico locacao,
			ModeloDeRespostaServico modeloDeResposta,
			PatrocinadorServico patrocinador) {
		super(segurancaServico);

		this.autorizacaoDeCategoriaEspecial = Objects.requireNonNull(autorizacaoDeCategoriaEspecial);
		this.publicacao = Objects.requireNonNull(publicacao);
		this.denuncia = Objects.requireNonNull(denuncia);
		this.comunicado = Objects.requireNonNull(comunicado);
		this.repasse = Objects.requireNonNull(repasse);
		this.locacao = Objects.requireNonNull(locacao);
		this.modeloDeResposta = Objects.requireNonNull(modeloDeResposta);
		this.patrocinador = Objects.requireNonNull(patrocinador);
		this.eventoServico = Objects.requireNonNull(eventoServico);
		this.chamadoServico = Objects.requireNonNull(chamadoServico);
		this.pedidoServico = Objects.requireNonNull(pedidoServico);
		this.filaEsperaServico = Objects.requireNonNull(filaEsperaServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		var evento = eventoServico.criarAutorizacoes(Optional.empty());
		var chamado = chamadoServico.criarAutorizacoes(Optional.empty());

		var pedido = pedidoServico.criarAutorizacoes(Optional.empty());
		var filaEspera = filaEsperaServico.criarAutorizacoes(Optional.empty());

		return new AutenticacaoRecurso(segurancaServico.getUsuario(), evento, chamado, pedido, filaEspera,
				autorizacaoDeCategoriaEspecial.criarAutorizacoes(Optional.empty()),
				publicacao.criarAutorizacoes(Optional.empty()),
				denuncia.criarAutorizacoes(Optional.empty()),
				comunicado.criarAutorizacoes(Optional.empty()),
				repasse.criarAutorizacoes(Optional.empty()),
				locacao.criarAutorizacoes(Optional.empty()),
				modeloDeResposta.criarAutorizacoes(Optional.empty()),
				patrocinador.criarAutorizacoes(Optional.empty()));
	}
}

package school.cesar.bilhetepass.ui.backend.vendas.filaespera;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaProjecao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

@RestController
@RequestMapping(Backend.PREFIXO + "vendas/fila-espera")
public class FilaEsperaControlador extends
		AgregadoControladorAbstrato<FilaEsperaIdentificador, FilaEspera, FilaEsperaAutorizacoes, FilaEsperaProjecao, FilaEsperaConsulta> {
	private final FilaEsperaServico servico;

	public FilaEsperaControlador(FilaEsperaServico servico, FilaEsperaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("entrar")
	public IdentificadorRecurso entrar(@RequestBody LoteRecurso recurso) {
		Objects.requireNonNull(recurso);

		var entrada = servico.entrar(new LoteIdentificador(recurso.lote()));

		return new IdentificadorRecurso(entrada.getIdentificador().orElseThrow().toString());
	}

	@GetMapping("{identificador}/posicao")
	public PosicaoRecurso posicao(@PathVariable FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return new PosicaoRecurso(servico.posicao(identificador));
	}

	/**
	 * Aceita a oferta e devolve o identificador do pedido reservado.
	 */
	@PostMapping("{identificador}/aceitar")
	public IdentificadorRecurso aceitarOferta(@PathVariable FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		var pedido = servico.aceitarOferta(identificador);

		return new IdentificadorRecurso(pedido.getIdentificador().orElseThrow().toString());
	}

	@PostMapping("{identificador}/recusar")
	public void recusarOferta(@PathVariable FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.recusarOferta(identificador);
	}

	@PostMapping("{identificador}/sair")
	public void sairDaFila(@PathVariable FilaEsperaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.sairDaFila(identificador);
	}
}

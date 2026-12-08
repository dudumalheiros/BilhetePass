package school.cesar.bilhetepass.ui.backend.espacos.locacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoConsulta;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoProjecao;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoIdentificador;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoServico;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.IEspacoConsulta;

@RestController
@RequestMapping(Backend.PREFIXO + "espacos/locacao")
public class LocacaoControlador extends AgregadoControladorAbstrato<LocacaoIdentificador, Locacao,
		AgregadoAutorizacoes<Locacao>, LocacaoProjecao, LocacaoConsulta> {
	private final LocacaoServico servico;
	private final IEspacoConsulta espacos;

	public LocacaoControlador(LocacaoServico servico, LocacaoAplicacaoServico aplicacao, IEspacoConsulta espacos) {
		super(servico, aplicacao);
		this.servico = servico;
		this.espacos = espacos;
	}

	public record Solicitar(String espaco, String finalidade, int publico, LocalDateTime inicio, LocalDateTime fim) {
	}

	public record Pagar(Locacao.FormaPagamento forma) {
	}

	public record EspacoDisponivel(String codigo, String nome, String cidade, int capacidade, BigDecimal valorHora) {
	}

	@GetMapping("espacos")
	public List<EspacoDisponivel> espacos() {
		return espacos.listar().stream().map(e -> new EspacoDisponivel(e.codigo(), e.nome(), e.cidade(),
				e.capacidade(), e.valorHora().getValor())).toList();
	}

	@PostMapping("solicitar")
	public LocacaoIdentificador solicitar(@RequestBody Solicitar r) {
		return servico.solicitar(r.espaco(), r.finalidade(), r.publico(), r.inicio(), r.fim()).getIdentificador()
				.orElseThrow();
	}

	@PostMapping("{id}/pagar")
	public void pagar(@PathVariable LocacaoIdentificador id, @RequestBody Pagar r) {
		servico.pagar(id, r.forma());
	}

	@PostMapping("{id}/cancelar")
	public void cancelar(@PathVariable LocacaoIdentificador id) {
		servico.cancelar(id);
	}
}

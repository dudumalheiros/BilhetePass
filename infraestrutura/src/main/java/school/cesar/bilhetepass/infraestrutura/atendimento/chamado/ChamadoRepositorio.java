package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoServico;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Mensagem;
import school.cesar.bilhetepass.dominio.atendimento.chamado.MensagemIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IChamadoRepositorio;

public class ChamadoRepositorio extends AgregadoRepositorioAbstrato<ChamadoIdentificador, Chamado, String, ChamadoJpa>
		implements IChamadoRepositorio {
	private final IChamadoRepositorioJpa repositorioJpa;

	public ChamadoRepositorio(IChamadoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ChamadoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected ChamadoJpa paraJpa(Chamado agregado) {
		Objects.requireNonNull(agregado);

		var mensagens = agregado.getMensagens().stream().map(ChamadoRepositorio::paraJpa).toList();

		return new ChamadoJpa(agregado.getIdentificador().orElseThrow().toString(), agregado.getPedido().toString(),
				agregado.getEvento().toString(), agregado.getComprador(), agregado.getTipo(), agregado.getSituacao(),
				agregado.getResolucao().orElse(null), agregado.getDecisao().orElse(null),
				agregado.getValorEstornado().map(Dinheiro::getValor).orElse(null), agregado.getAbertoEm(),
				agregado.getDecididoEm().orElse(null), mensagens);
	}

	private static MensagemJpa paraJpa(Mensagem mensagem) {
		return new MensagemJpa(mensagem.getIdentificador().orElseThrow().toString(), mensagem.getAutor(),
				mensagem.getTexto(), mensagem.getEnviadaEm());
	}

	@Override
	protected Chamado paraAgregado(ChamadoJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		List<Mensagem> mensagens = entidadeJpa.getMensagens().stream().map(ChamadoRepositorio::paraAgregado).toList();

		return new Chamado(new ChamadoIdentificador(entidadeJpa.getIdentificador()),
				new PedidoIdentificador(entidadeJpa.getPedido()), new EventoIdentificador(entidadeJpa.getEvento()),
				entidadeJpa.getComprador(), entidadeJpa.getTipo(), Optional.of(entidadeJpa.getSituacao()),
				Optional.of(mensagens), Optional.ofNullable(entidadeJpa.getResolucao()),
				Optional.ofNullable(entidadeJpa.getDecisao()),
				Optional.ofNullable(entidadeJpa.getValorEstornado()).map(Dinheiro::new), entidadeJpa.getAbertoEm(),
				Optional.ofNullable(entidadeJpa.getDecididoEm()));
	}

	private static Mensagem paraAgregado(MensagemJpa entidadeJpa) {
		return new Mensagem(new MensagemIdentificador(entidadeJpa.getIdentificador()), entidadeJpa.getAutor(),
				entidadeJpa.getTexto(), entidadeJpa.getEnviadaEm());
	}

	@Override
	protected String paraIdentificadorJpa(ChamadoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return identificador.toString();
	}

	@Override
	public boolean existeReembolsoEmAnalise(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		return repositorioJpa.existeReembolsoEmAnalise(pedido.toString());
	}

	@Override
	public boolean existeAutorizacaoDeCategoriaEspecial(String comprador, String categoria) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(categoria);

		return repositorioJpa.existeAutorizacaoDeCategoriaEspecial(comprador, categoria);
	}
}

package school.cesar.bilhetepass.infraestrutura.comunidade;

import org.springframework.stereotype.Component;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.*;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.*;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.IPedidoRepositorioJpa;

@Component
public record ConsultaComunidade(IPedidoRepositorioJpa pedidos, IEquipeRepositorioJpa equipe,
		IContatoUsuarioConsulta contatos) implements IPresencaConsulta, IEquipeComunidadeConsulta {
	@Override
	public boolean compareceu(EventoIdentificador evento, String titular) {
		return contatos.buscarEmail(titular).map(email -> pedidos.compareceu(evento.toString(), email.toString()))
				.orElse(false);
	}

	@Override
	public boolean integraEquipe(String usuario, EventoIdentificador evento) {
		return equipe.existsById(new EquipeJpaId(usuario, evento.toString()));
	}
}

package school.cesar.bilhetepass.infraestrutura.comunicacao.seguimento;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.Seguimento;

@Entity
@Table(name = "SGM_SEGUIMENTO", uniqueConstraints = @UniqueConstraint(columnNames = { "SGM_SEGUIDOR", "SGM_ORGANIZADOR" }))
public class SeguimentoJpa implements IAgregadoJpa<Seguimento> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SGM_ID")
	@Nullable Long id;

	@Column(name = "SGM_SEGUIDOR")
	@NotNull
	@Size(max = 100)
	String seguidor;

	@Column(name = "SGM_ORGANIZADOR")
	@NotNull
	@Size(max = 100)
	String organizador;

	@Column(name = "SGM_DESDE")
	@NotNull
	Instant desde;

	protected SeguimentoJpa() {
	}
}

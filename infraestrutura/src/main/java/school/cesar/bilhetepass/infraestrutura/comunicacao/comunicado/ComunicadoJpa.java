package school.cesar.bilhetepass.infraestrutura.comunicacao.comunicado;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;

@Entity
@Table(name = "CMN_COMUNICADO")
public class ComunicadoJpa implements IAgregadoJpa<Comunicado> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CMN_ID")
	@Nullable Long id;

	@Column(name = "EVE_ID")
	@NotNull
	@Size(max = 40)
	String evento;

	@Column(name = "LOT_ID")
	@Nullable String lote;

	@Column(name = "CMN_AUDIENCIA")
	@NotNull
	@Size(max = 12)
	String audiencia;

	@Column(name = "CMN_AUTOR")
	@NotNull
	@Size(max = 100)
	String autor;

	@Column(name = "CMN_ASSUNTO")
	@NotNull
	@Size(max = 150)
	String assunto;

	@Column(name = "CMN_TEXTO", columnDefinition = "text")
	@NotNull
	String texto;

	@Column(name = "CMN_ENVIADO_EM")
	@NotNull
	Instant enviadoEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "DST_DESTINATARIO", joinColumns = @JoinColumn(name = "CMN_ID"))
	@Column(name = "DST_USUARIO")
	List<String> destinatarios = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ENQ_OPCAO", joinColumns = @JoinColumn(name = "CMN_ID"))
	@OrderColumn(name = "ENQ_IX")
	@Column(name = "ENQ_TEXTO")
	List<String> opcoes = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "ENQ_VOTO", joinColumns = @JoinColumn(name = "CMN_ID"), uniqueConstraints = @UniqueConstraint(columnNames = {
			"CMN_ID", "VOT_USUARIO" }))
	List<VotoJpa> votos = new ArrayList<>();

	protected ComunicadoJpa() {
	}
}

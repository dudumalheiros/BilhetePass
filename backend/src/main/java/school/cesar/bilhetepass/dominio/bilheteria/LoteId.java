package school.cesar.bilhetepass.dominio.bilheteria;

import java.util.UUID;

public record LoteId(UUID valor) {
    public static LoteId novo()            { return new LoteId(UUID.randomUUID()); }
    public static LoteId de(String valor)  { return new LoteId(UUID.fromString(valor)); }
}

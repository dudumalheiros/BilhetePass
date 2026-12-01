package school.cesar.bilhetepass.bdd;

import java.time.*;

class RelogioDeTeste extends Clock {
    private Instant agora;

    RelogioDeTeste(Instant inicio) { this.agora = inicio; }

    void avancar(Duration quanto) { agora = agora.plus(quanto); }

    @Override public ZoneId getZone()               { return ZoneId.systemDefault(); }
    @Override public Clock withZone(ZoneId zone)    { return this; }
    @Override public Instant instant()              { return agora; }
}

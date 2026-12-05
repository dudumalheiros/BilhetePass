import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { OfertaComponent } from './oferta.component';
import { Oferta } from '../../../compartilhado/consultas';
import { eventoVazio } from '../evento';

describe('Oferta do evento', () => {
  it('envia os dois lotes e a quantidade na redistribuição', async () => {
    const recurso: Oferta = {
      ...eventoVazio(),
      identificador: 'E1',
      tipos: [],
      lotes: [],
      cupons: [],
      cotaCortesias: 1,
      cortesiasEmitidas: 0,
    };
    await TestBed.configureTestingModule({
      imports: [OfertaComponent],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { data: of({ recurso }) } },
      ],
    }).compileComponents();
    const componente = TestBed.createComponent(OfertaComponent).componentInstance;
    const enviar = vi.spyOn(componente, 'enviar').mockResolvedValue(undefined);
    componente.origem = 'L1';
    componente.destino = 'L2';
    componente.vagas = 3;
    await componente.redistribuir();
    expect(enviar).toHaveBeenCalledWith(
      'backend/eventos/evento/E1/oferta/lotes/redistribuir',
      { origem: 'L1', destino: 'L2', quantidade: 3 },
      expect.any(String),
      undefined,
    );
  });
});

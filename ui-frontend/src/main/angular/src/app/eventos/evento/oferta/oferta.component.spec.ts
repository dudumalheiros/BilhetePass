import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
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

  it('oferece como titular da cortesia somente as contas cadastradas', async () => {
    const recurso: Oferta = {
      ...eventoVazio(),
      identificador: 'E1',
      tipos: [],
      lotes: [],
      cupons: [],
      cotaCortesias: 1,
      cortesiasEmitidas: 0,
    };
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [OfertaComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { data: of({ recurso }) } },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(OfertaComponent);
    fixture.componentInstance.mostrar('Cortesias');
    TestBed.inject(HttpTestingController)
      .expectOne('backend/eventos/evento/E1/oferta/cortesias/titulares')
      .flush(['a', 'u']);
    fixture.detectChanges();
    await fixture.whenStable();

    const tela = fixture.nativeElement as HTMLElement;
    const opcoes = Array.from(tela.querySelectorAll('select[name="titular"] option'), (o) => o.textContent?.trim());
    expect(opcoes).toEqual(['Selecione uma conta cadastrada', 'a', 'u']);
    expect(tela.querySelector('input[name="titular"]')).toBeNull();
  });

  it('recusa cupom com validade fora do período de vendas do evento', async () => {
    const recurso: Oferta = {
      ...eventoVazio(),
      identificador: 'E1',
      termino: '2026-12-20T23:00:00',
      tipos: [{ codigo: 'GERAL', nome: 'Geral' }],
      lotes: [
        {
          identificador: 'L1',
          nome: 'Pista',
          codigoTipo: 'GERAL',
          encerrado: false,
          quantidade: 10,
          preco: { valor: 50 },
          vigencia: { inicio: '2026-12-01T00:00:00', fim: '2026-12-19T23:59:00' },
        },
      ],
      cupons: [],
      cotaCortesias: 0,
      cortesiasEmitidas: 0,
    };
    TestBed.resetTestingModule();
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

    componente.campanha = { ...componente.campanha, codigo: 'NATAL', inicio: '2026-12-10T00:00', fim: '2026-12-25T00:00' };
    expect(componente.campanhaForaDoPeriodo()).toBe(true);
    await componente.salvarCampanha();
    expect(enviar).not.toHaveBeenCalled();

    componente.campanha = { ...componente.campanha, inicio: '2026-11-20T00:00', fim: '2026-12-15T00:00' };
    expect(componente.campanhaForaDoPeriodo()).toBe(true);

    componente.campanha = { ...componente.campanha, inicio: '2026-12-10T00:00', fim: '2026-12-20T23:00' };
    expect(componente.campanhaForaDoPeriodo()).toBe(false);

    componente.campanha = { ...componente.campanha, inicio: '', fim: '' };
    expect(componente.campanhaSemPeriodo()).toBe(false);
    expect(componente.campanhaForaDoPeriodo()).toBe(false);
    await componente.salvarCampanha();
    expect(enviar).toHaveBeenCalledWith(
      'backend/eventos/evento/E1/oferta/campanhas/cadastrar',
      expect.objectContaining({ vigencia: { inicio: null, fim: null } }),
      expect.any(String),
      expect.any(Function),
    );
  });
});

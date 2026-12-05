import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AnaliseComponent } from './analise.component';

async function abrir(equipe: boolean) {
  const recurso = {
    detalhe: {
      agregado: {
        identificador: '7',
        comprador: 'u',
        evento: 'E2',
        categoria: 'MEIA',
        referenciaComprovante: 'doc',
        decisao: null,
      },
    },
    permissoes: { equipe },
  };
  await TestBed.configureTestingModule({
    imports: [AnaliseComponent],
    providers: [
      provideHttpClient(),
      provideRouter([]),
      { provide: ActivatedRoute, useValue: { data: of({ recurso }) } },
    ],
  }).compileComponents();
  const f = TestBed.createComponent(AnaliseComponent);
  await f.whenStable();
  return f;
}
describe('Análise de categoria especial', () => {
  it('mostra o comprovante ao comprador e reserva as ações à equipe', async () => {
    const f = await abrir(false);
    expect(f.nativeElement.textContent).toContain('doc');
    expect(f.nativeElement.querySelector('form')).toBeNull();
  });
  it('aprova com um clique sem pedir datas', async () => {
    const f = await abrir(true);
    expect(f.nativeElement.querySelector('form')).not.toBeNull();
    const c = f.componentInstance,
      enviar = vi.spyOn(c, 'enviar').mockResolvedValue(undefined);
    expect(f.nativeElement.querySelector('input[type="datetime-local"]')).toBeNull();
    f.nativeElement.querySelector('button[type="button"]').click();
    expect(enviar).toHaveBeenCalledWith(
      'backend/atendimento/autorizacao-de-categoria-especial/7/aprovar',
      {},
      expect.any(String),
    );
  });
});

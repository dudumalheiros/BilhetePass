import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ServicoAutenticacao } from '../../../d5';
import { PesquisaComponent } from './pesquisa.component';

/** Comprador: não pode incluir eventos. Organizador: pode. */
const sessao = (incluiEventos: boolean) => ({
  autorizacoesDe: (agregado: string) => (agregado === 'evento' ? { incluir: incluiEventos } : undefined),
  usuarioAtual: () => (incluiEventos ? 'a' : 'u'),
  autenticado: () => true,
});

async function abrir(incluiEventos: boolean) {
  const data = {
    eventos: [{ identificador: 'E1', nome: 'Festival' }],
    recurso: { consulta: { indicePagina: 0, tamanhoPagina: 10 }, resultado: { total: 0, projecoes: [] } },
  };
  TestBed.configureTestingModule({
    imports: [PesquisaComponent],
    providers: [
      provideHttpClient(), provideRouter([]),
      { provide: ActivatedRoute, useValue: {
        data: of(data), snapshot: { data, queryParamMap: convertToParamMap({ evento: 'inventado' }) },
      } },
      { provide: ServicoAutenticacao, useValue: sessao(incluiEventos) },
    ],
  });
  const fixture = TestBed.createComponent(PesquisaComponent);
  await fixture.whenStable();
  return fixture;
}

it('oferece apenas códigos cadastrados e ignora código inválido na URL', async () => {
  const fixture = await abrir(false);
  const campo: HTMLSelectElement = fixture.nativeElement.querySelector('select[name="evento"]');
  expect(campo.value).toBe('');
  expect(Array.from(campo.options, o => o.text)).toEqual(['Selecione um evento', 'Festival (E1)']);
  const enviar = vi.spyOn(fixture.componentInstance, 'enviar').mockResolvedValue(undefined);
  fixture.componentInstance.evento = 'inventado';
  await fixture.componentInstance.solicitar();
  expect(enviar).not.toHaveBeenCalled();
});

it('não oferece a solicitação ao organizador, que apenas analisa', async () => {
  const fixture = await abrir(true);
  expect(fixture.nativeElement.querySelector('select[name="evento"]')).toBeNull();
  expect(fixture.nativeElement.textContent).toContain('Solicitações');
});

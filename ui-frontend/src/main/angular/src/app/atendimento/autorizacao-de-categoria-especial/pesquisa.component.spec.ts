import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { PesquisaComponent } from './pesquisa.component';

it('oferece apenas códigos cadastrados e ignora código inválido na URL', async () => {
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
    ],
  });
  const fixture = TestBed.createComponent(PesquisaComponent);
  await fixture.whenStable();
  const campo: HTMLSelectElement = fixture.nativeElement.querySelector('select[name="evento"]');
  expect(campo.value).toBe('');
  expect(Array.from(campo.options, o => o.text)).toEqual(['Selecione um evento', 'E1']);
  const enviar = vi.spyOn(fixture.componentInstance, 'enviar').mockResolvedValue(undefined);
  fixture.componentInstance.evento = 'inventado';
  await fixture.componentInstance.solicitar();
  expect(enviar).not.toHaveBeenCalled();
});

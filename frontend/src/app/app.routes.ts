import { Routes } from '@angular/router';
import { LibrosComponent } from './libros/libros.component';
import { PrestamosComponent } from './prestamos/prestamos.component';

export const routes: Routes = [
  { path: '', redirectTo: 'libros', pathMatch: 'full' },
  { path: 'libros', component: LibrosComponent, title: 'BiblioTech - Catalogo' },
  { path: 'prestamos', component: PrestamosComponent, title: 'BiblioTech - Prestamos' },
  { path: '**', redirectTo: 'libros' },
];

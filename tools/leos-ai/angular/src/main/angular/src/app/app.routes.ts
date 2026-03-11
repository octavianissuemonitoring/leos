import { Routes } from '@angular/router';

export const routes: Routes = [
    { path: '', redirectTo: 'classifier', pathMatch: 'full' },
    { path: 'index.jsp', redirectTo: 'classifier' },
    { path: 'classifier', loadChildren: () => import('./features/classifier/classifier.routes').then(m => m.HOME_ROUTES) },
];

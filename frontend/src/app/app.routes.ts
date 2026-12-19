import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { adminGuard } from './guards/admin.guard';
import { passwordChangeGuard, requirePasswordChangeGuard, privacyAcceptGuard, requirePrivacyAcceptGuard } from './guards/password-change.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'devices' },
  // Anciennes URLs / favoris éventuels → inventaire pièces actuel
  { path: 'pieces', pathMatch: 'full', redirectTo: 'devices/pieces' },
  { path: 'piece', pathMatch: 'full', redirectTo: 'devices/pieces' },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then((m) => m.LoginComponent)
  },
  {
    path: 'forgot-password',
    loadComponent: () =>
      import('./pages/forgot-password/forgot-password.component').then((m) => m.ForgotPasswordComponent)
  },
  {
    path: 'reset-password',
    loadComponent: () =>
      import('./pages/reset-password/reset-password.component').then((m) => m.ResetPasswordComponent)
  },
  {
    path: 'confidentialite',
    loadComponent: () =>
      import('./pages/privacy/privacy.component').then((m) => m.PrivacyComponent)
  },
  {
    path: 'public/r/:token',
    loadComponent: () =>
      import('./pages/public-mas-regles/public-mas-regles.component').then(
        (m) => m.PublicMasReglesComponent
      )
  },
  {
    path: 'public/r/:token/regles/:regleId',
    loadComponent: () =>
      import('./pages/public-regle-viewer/public-regle-viewer.component').then(
        (m) => m.PublicRegleViewerComponent
      )
  },
  {
    path: 'public/parc/:token',
    loadComponent: () =>
      import('./pages/public-parc/public-parc.component').then((m) => m.PublicParcComponent)
  },
  {
    path: 'public/parc/:token/machines/:id',
    loadComponent: () =>
      import('./pages/public-parc-machine/public-parc-machine.component').then(
        (m) => m.PublicParcMachineComponent
      )
  },
  {
    path: 'change-password',
    canActivate: [requirePasswordChangeGuard],
    loadComponent: () =>
      import('./pages/change-password/change-password.component').then((m) => m.ChangePasswordComponent)
  },
  {
    path: 'accept-privacy',
    canActivate: [requirePrivacyAcceptGuard],
    loadComponent: () =>
      import('./pages/accept-privacy/accept-privacy.component').then((m) => m.AcceptPrivacyComponent)
  },
  {
    path: '',
    canActivate: [authGuard, passwordChangeGuard, privacyAcceptGuard],
    runGuardsAndResolvers: 'always',
    loadComponent: () => import('./layout/shell.component').then((m) => m.ShellComponent),
    children: [
      {
        path: 'todos',
        loadComponent: () =>
          import('./pages/todo-list/todo-list.component').then((m) => m.TodoListComponent)
      },
      {
        path: 'devices',
        loadComponent: () =>
          import('./pages/device-list/device-list.component').then((m) => m.DeviceListComponent)
      },
      {
        path: 'devices/pieces',
        loadComponent: () =>
          import('./pages/device-pieces/device-pieces.component').then((m) => m.DevicePiecesComponent)
      },
      {
        path: 'devices/stock',
        loadComponent: () =>
          import('./pages/device-stock/device-stock.component').then((m) => m.DeviceStockComponent)
      },
      {
        path: 'devices/utiliser',
        loadComponent: () =>
          import('./pages/device-use/device-use.component').then((m) => m.DeviceUseComponent)
      },
      {
        path: 'devices/interventions',
        loadComponent: () =>
          import('./pages/intervention-list/intervention-list.component').then(
            (m) => m.InterventionListComponent
          )
      },
      {
        path: 'devices/new',
        loadComponent: () =>
          import('./pages/device-form/device-form.component').then((m) => m.DeviceFormComponent)
      },
      {
        path: 'devices/:id/edit',
        loadComponent: () =>
          import('./pages/device-form/device-form.component').then((m) => m.DeviceFormComponent)
      },
      {
        path: 'devices/:id',
        loadComponent: () =>
          import('./pages/device-detail/device-detail.component').then((m) => m.DeviceDetailComponent)
      },
      {
        path: 'order-request',
        loadComponent: () =>
          import('./pages/order-request-form/order-request-form.component').then(
            (m) => m.OrderRequestFormComponent
          )
      },
      {
        path: 'order-requests',
        loadComponent: () =>
          import('./pages/order-request-list/order-request-list.component').then(
            (m) => m.OrderRequestListComponent
          )
      },
      {
        path: 'order-timeline',
        loadComponent: () =>
          import('./pages/order-timeline/order-timeline.component').then(
            (m) => m.OrderTimelineComponent
          )
      },
      {
        path: 'mas',
        loadComponent: () => import('./pages/mas-list/mas-list.component').then((m) => m.MasListComponent)
      },
      {
        path: 'mas/etiquettes-qr',
        loadComponent: () =>
          import('./pages/mas-qr-labels/mas-qr-labels.component').then((m) => m.MasQrLabelsComponent)
      },
      {
        path: 'mas/suivi',
        loadComponent: () =>
          import('./pages/mas-suivi/mas-suivi.component').then((m) => m.MasSuiviComponent)
      },
      {
        path: 'mas/nettoyage',
        loadComponent: () =>
          import('./pages/mas-nettoyage/mas-nettoyage.component').then((m) => m.MasNettoyageComponent)
      },
      {
        path: 'mas/arrets-maintenance',
        loadComponent: () =>
          import('./pages/arret-maintenance/arret-maintenance.component').then(
            (m) => m.ArretMaintenanceComponent
          )
      },
      {
        path: 'mas/regles-jeux',
        loadComponent: () =>
          import('./pages/regles-jeux/regles-jeux.component').then((m) => m.ReglesJeuxComponent)
      },
      {
        path: 'mas/regles-jeux/:id',
        loadComponent: () =>
          import('./pages/regle-jeux-viewer/regle-jeux-viewer.component').then(
            (m) => m.RegleJeuxViewerComponent
          )
      },
      {
        path: 'mas/visites-quadri',
        loadComponent: () =>
          import('./pages/visite-quadri/visite-quadri.component').then((m) => m.VisiteQuadriComponent)
      },
      {
        path: 'mas/interventions',
        loadComponent: () =>
          import('./pages/intervention-technique-list/intervention-technique-list.component').then(
            (m) => m.InterventionTechniqueListComponent
          )
      },
      {
        path: 'mas/interventions/new',
        loadComponent: () =>
          import('./pages/intervention-technique-form/intervention-technique-form.component').then(
            (m) => m.InterventionTechniqueFormComponent
          )
      },
      {
        path: 'mas/fit',
        loadComponent: () => import('./pages/fit-list/fit-list.component').then((m) => m.FitListComponent)
      },
      {
        path: 'mas/fit/new',
        loadComponent: () => import('./pages/fit-new/fit-new.component').then((m) => m.FitNewComponent)
      },
      {
        path: 'mas/fit/feuille',
        loadComponent: () =>
          import('./pages/fit-feuille/fit-feuille.component').then((m) => m.FitFeuilleComponent)
      },
      {
        path: 'mas/fit/:id',
        loadComponent: () =>
          import('./pages/fit-detail/fit-detail.component').then((m) => m.FitDetailComponent)
      },
      {
        path: 'mas/new',
        loadComponent: () => import('./pages/mas-form/mas-form.component').then((m) => m.MasFormComponent)
      },
      {
        path: 'mas/:id/edit',
        loadComponent: () => import('./pages/mas-form/mas-form.component').then((m) => m.MasFormComponent)
      },
      {
        path: 'mas/:id',
        loadComponent: () =>
          import('./pages/mas-detail/mas-detail.component').then((m) => m.MasDetailComponent)
      },
      {
        path: 'sfm',
        loadComponent: () => import('./pages/sfm-list/sfm-list.component').then((m) => m.SfmListComponent)
      },
      {
        path: 'sfm/new',
        loadComponent: () => import('./pages/sfm-form/sfm-form.component').then((m) => m.SfmFormComponent)
      },
      {
        path: 'sfm/:id/edit',
        loadComponent: () => import('./pages/sfm-form/sfm-form.component').then((m) => m.SfmFormComponent)
      },
      {
        path: 'sfm/:id',
        loadComponent: () =>
          import('./pages/sfm-detail/sfm-detail.component').then((m) => m.SfmDetailComponent)
      },
      {
        path: 'users',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./pages/user-list/user-list.component').then((m) => m.UserListComponent)
      },
      {
        path: 'users/new',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./pages/user-form/user-form.component').then((m) => m.UserFormComponent)
      },
      {
        path: 'users/:id/edit',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./pages/user-form/user-form.component').then((m) => m.UserFormComponent)
      },
      {
        path: 'parc',
        loadComponent: () =>
          import('./pages/parc-informatique/parc-informatique.component').then(
            (m) => m.ParcInformatiqueComponent
          )
      },
      {
        path: 'parc/machines/new',
        loadComponent: () =>
          import('./pages/machine-info-form/machine-info-form.component').then(
            (m) => m.MachineInfoFormComponent
          )
      },
      {
        path: 'parc/machines/:id/edit',
        loadComponent: () =>
          import('./pages/machine-info-form/machine-info-form.component').then(
            (m) => m.MachineInfoFormComponent
          )
      },
      {
        path: 'parc/machines/:id',
        loadComponent: () =>
          import('./pages/machine-info-detail/machine-info-detail.component').then(
            (m) => m.MachineInfoDetailComponent
          )
      },
      {
        path: 'setup',
        loadComponent: () => import('./pages/setup/setup.component').then((m) => m.SetupComponent)
      },
      {
        path: 'ai',
        loadComponent: () =>
          import('./pages/ai-assistant/ai-assistant.component').then((m) => m.AiAssistantComponent)
      }
    ]
  },
  { path: '**', redirectTo: 'devices' }
];

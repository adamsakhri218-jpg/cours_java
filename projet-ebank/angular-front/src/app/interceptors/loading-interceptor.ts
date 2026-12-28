import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { finalize } from 'rxjs';
import { LoadingService } from '../services/loading-service';

export const loadingInterceptor: HttpInterceptorFn = (req, next) => {
  const loadingService = inject(LoadingService);
  // avant l'envoi de la requete
  loadingService.setLoading(true);
  // quand la reponse arrive, ou en cas d'erreur
  return next(req).pipe(finalize(() => loadingService.setLoading(false)));
};

import { HttpInterceptorFn } from '@angular/common/http';

/**
 * Attaches the Authorization header to outgoing API requests
 * when a token is available in localStorage.
 *
 * Replace the storage mechanism with your auth service / token store.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('auth_token');

  if (token && req.url.startsWith('/api')) {
    const cloned = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
    return next(cloned);
  }

  return next(req);
};

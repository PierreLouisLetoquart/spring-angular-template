import { HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/**
 * Global HTTP error interceptor.
 *
 * Catches HTTP errors and performs centralised handling:
 * - 401 Unauthorized  -> clears token, could redirect to login
 * - 403 Forbidden     -> logs access denial
 * - 5xx Server errors -> logs with detail from RFC 9457 ProblemDetail body
 *
 * Always re-throws so component-level handlers still work.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error) => {
      switch (error.status) {
        case 401:
          localStorage.removeItem('auth_token');
          // TODO: inject Router and navigate to /login when auth is wired up
          console.error('[HTTP 401] Unauthorized — token cleared');
          break;

        case 403:
          console.error('[HTTP 403] Forbidden:', req.url);
          break;

        case 0:
          console.error('[HTTP 0] Network error — server may be unreachable:', req.url);
          break;

        default:
          if (error.status >= 500) {
            console.error(
              `[HTTP ${error.status}] Server error:`,
              error.error?.detail ?? error.message,
            );
          } else if (error.status >= 400) {
            console.warn(
              `[HTTP ${error.status}] Client error:`,
              error.error?.detail ?? error.message,
            );
          }
          break;
      }

      return throwError(() => error);
    }),
  );
};

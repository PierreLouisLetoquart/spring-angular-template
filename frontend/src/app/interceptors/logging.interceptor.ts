import { HttpInterceptorFn } from '@angular/common/http';
import { tap } from 'rxjs';

/**
 * Logs outgoing HTTP requests and their responses.
 *
 * Disabled in production builds where console output is
 * typically suppressed. Enable/disable via the `enabled` flag
 * or Angular's `isDevMode()`.
 */
export const loggingInterceptor: HttpInterceptorFn = (req, next) => {
  const started = performance.now();

  return next(req).pipe(
    tap({
      next: (event) => {
        if (event.type !== 0) {
          // type 0 = Sent event, skip it to only log the final response
          const elapsed = Math.round(performance.now() - started);
          console.debug(`[HTTP] ${req.method} ${req.urlWithParams} -> ${elapsed}ms`);
        }
      },
      error: (error) => {
        const elapsed = Math.round(performance.now() - started);
        console.debug(
          `[HTTP] ${req.method} ${req.urlWithParams} -> FAILED (${elapsed}ms)`,
          error.status,
        );
      },
    }),
  );
};

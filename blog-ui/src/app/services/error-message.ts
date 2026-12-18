import { HttpErrorResponse } from '@angular/common/http';

/** Turns a backend ErrorResponse (message + details) into one readable string. */
export function errorMessage(err: HttpErrorResponse, fallback = 'Something went wrong'): string {
  if (err.status === 0) {
    return 'Cannot reach the server. Is the API Gateway (port 8080) running?';
  }
  const body = err.error;
  if (body?.details?.length) {
    return body.details.join(' | ');
  }
  return body?.message || fallback;
}

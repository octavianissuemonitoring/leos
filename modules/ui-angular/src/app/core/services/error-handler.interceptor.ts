import {
  HttpContextToken,
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { EuiAppShellService, EuiGrowlService } from '@eui/core';
import { TranslateService } from '@ngx-translate/core';
import { catchError, Observable, throwError } from 'rxjs';

/**
 * Use this interceptor to prevent error handling from the backend.
 *
 * @use this.http.get(url, { context: new HttpContext().set(IS_ERROR_INTERCEPTION_ENABLED, (err) => err.status !== 500) })
 */
export const IS_ERROR_INTERCEPTION_ENABLED = new HttpContextToken(
  () => (err: HttpErrorResponse) => true,
);

@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
  constructor(
    private euiAppShellService: EuiAppShellService,
    private euiGrowl: EuiGrowlService,
    private router: Router,
    private translate: TranslateService,
  ) {}

  intercept(
    req: HttpRequest<any>,
    next: HttpHandler,
  ): Observable<HttpEvent<any>> {
    return next.handle(req).pipe(
      catchError((err: HttpErrorResponse) => {
        const isEnabled = req.context.get(IS_ERROR_INTERCEPTION_ENABLED)(err);

        if (isEnabled) {
          if (err.status === 401) {
            void this.router.navigate(['error/unauthorized'], {
              replaceUrl: true,
            });
          } else if (err.status === 403) {
            void this.router.navigate(['error/forbidden'], {
              replaceUrl: true,
            });
          } else if (err.status === 404) {
            void this.router.navigate(['error/page-not-found'], {
              replaceUrl: true,
            });
          } else if (err.status >= 400) {
            if (err.error instanceof Blob) {
              err.error
                .text()
                .then((text) => {
                  this.notifyError(text);
                })
                .catch((e) => {
                  console.log(e);
                });
            } else if (
              'type' in err.error &&
              typeof err.error.messageKey === 'string'
            ) {
              switch (err.error.type) {
                case 'WARNING':
                  this.notifyWarning(err.error.messageKey);
                  break;
                case 'ERROR':
                default:
                  this.notifyError(err.error.messageKey);
                  break;
              }
            } else {
              this.notifyError(`${err.error}`);
            }
          }
        }

        return throwError(() => err);
      }),
    );
  }

  private notifyError(message: string) {
    this.translate
      .get('global.notifications.title.error')
      .subscribe((title) => {
        this.euiAppShellService.isBlockDocumentActive = false;
        this.euiGrowl.growl({
          severity: 'danger',
          summary: title,
          detail: this.translate.instant(message),
          sticky: true,
        });
      });
  }

  private notifyWarning(message: string) {
    this.translate
      .get('global.notifications.title.warning')
      .subscribe((title) => {
        this.euiAppShellService.isBlockDocumentActive = false;
        this.euiGrowl.growl({
          severity: 'warning',
          summary: title,
          detail: this.translate.instant(message),
        })
      })
  }
}

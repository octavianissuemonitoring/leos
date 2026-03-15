import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { AuthInterceptor } from './auth.interceptor';

describe('AuthInterceptor', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        AuthInterceptor,
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
      ],
    }),
  );

  it('should be created', () => {
    const interceptor: AuthInterceptor = TestBed.inject(AuthInterceptor);
    expect(interceptor).toBeTruthy();
  });
});

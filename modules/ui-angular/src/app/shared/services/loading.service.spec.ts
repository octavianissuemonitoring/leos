import { HttpClientTestingModule } from '@angular/common/http/testing';
import { async, inject, TestBed } from '@angular/core/testing';
import { EuiAppShellService, EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';

import { LoadingService } from './loading.service';

describe('Service: Loading', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        LoadingService,
        { provide: EuiAppShellService, useValue: { isBlockDocumentActive: false } },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl', 'clearGrowl']) },
      ],
    });
  });

  it('should ...', inject([LoadingService], (service: LoadingService) => {
    expect(service).toBeTruthy();
  }));
});

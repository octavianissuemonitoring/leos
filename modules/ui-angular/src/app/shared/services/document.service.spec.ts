import { DOCUMENT } from '@angular/common';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from './document.service';

describe('DocumentService', () => {
  let service: DocumentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
        { provide: DOCUMENT, useValue: document },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading', 'showTask', 'hideTask']) },
      ],
    });
    service = TestBed.inject(DocumentService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalDetailsService } from './proposal-details.service';

describe('ProposalDetailsService', () => {
  let service: ProposalDetailsService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ProposalDetailsService,
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading', 'showTask', 'hideTask']) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
      ],
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
    });
    service = TestBed.inject(ProposalDetailsService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

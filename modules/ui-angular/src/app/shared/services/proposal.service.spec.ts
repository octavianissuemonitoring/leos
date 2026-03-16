import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { GLOBAL_CONFIG_TOKEN, I18nService } from '@eui/core';
import { Subject } from 'rxjs';

import { LoadingService } from '@/shared/services/loading.service';
import { ProposalService } from './proposal.service';

describe('ProposalService', () => {
  let service: ProposalService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        ProposalService,
        {
          provide: GLOBAL_CONFIG_TOKEN,
          useValue: { i18n: { i18nService: { defaultLanguage: 'en' } } },
        },
        {
          provide: I18nService,
          useValue: { getState: () => new Subject() },
        },
        {
          provide: LoadingService,
          useValue: jasmine.createSpyObj('LoadingService', ['setLoading', 'showTask', 'hideTask']),
        },
      ],
    });
    service = TestBed.inject(ProposalService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

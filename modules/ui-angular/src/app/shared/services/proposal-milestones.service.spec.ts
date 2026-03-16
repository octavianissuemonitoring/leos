import { DOCUMENT } from '@angular/common';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EuiAppShellService, EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';

import { ProposalMilestonesService } from './proposal-milestones.service';

describe('ProposalMilestonesService', () => {
  let service: ProposalMilestonesService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: EuiAppShellService, useValue: { isBlockDocumentActive: false } },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
        { provide: DOCUMENT, useValue: document },
      ],
    });
    service = TestBed.inject(ProposalMilestonesService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

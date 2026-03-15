import { TestBed } from '@angular/core/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { CreateProposalService } from './create-proposal.service';

describe('CreateProposalService', () => {
  let service: CreateProposalService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog', 'closeDialog']) },
      ],
    });
    service = TestBed.inject(CreateProposalService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

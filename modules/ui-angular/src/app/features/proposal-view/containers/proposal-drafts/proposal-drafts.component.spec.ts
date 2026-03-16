import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { CreateProposalService } from '@/shared/services/create-proposal.service';
import { LoadingService } from '@/shared/services/loading.service';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { EuiGrowlService } from '@eui/core';
import { ProposalDraftsComponent } from './proposal-drafts.component';

describe('ProposalDraftsComponent', () => {
  let component: ProposalDraftsComponent;
  let fixture: ComponentFixture<ProposalDraftsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalDraftsComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated'],
          { permissions$: new Subject() }) },
        { provide: CreateProposalService, useValue: jasmine.createSpyObj('CreateProposalService', ['createDocument']) },
        { provide: ActivatedRoute, useValue: { params: new Subject(), snapshot: { params: {} } } },
        { provide: CoEditionServiceWS, useValue: jasmine.createSpyObj('CoEditionServiceWS', ['connect'], { shouldReloadAfterUpdate: new Subject() }) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalDraftsComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

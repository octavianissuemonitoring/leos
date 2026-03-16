import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalMilestonesService } from '@/shared/services/proposal-milestones.service';
import { LoadingService } from '@/shared/services/loading.service';
import { EscapeHtmlPipe } from '@/shared/pipes/escape-html.pipe';
import { ProposalMilestoneViewComponent } from './proposal-milestone-view.component';

describe('ProposalMilestoneViewComponent', () => {
  let component: ProposalMilestoneViewComponent;
  let fixture: ComponentFixture<ProposalMilestoneViewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalMilestoneViewComponent, EscapeHtmlPipe],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: ProposalDetailsService, useValue: { permissions$: new Subject() } },
        {
          provide: ProposalMilestonesService,
          useValue: {
            readyToMergeStatus$: new Subject(),
            requestStoredDocumentAnnotations$: new Subject(),
            listMilestoneView: jasmine.createSpy('listMilestoneView').and.returnValue(new Subject()),
          },
        },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalMilestoneViewComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

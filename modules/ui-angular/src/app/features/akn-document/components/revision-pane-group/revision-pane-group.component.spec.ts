import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { Subject } from 'rxjs';

import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { MergeContributionsService } from '@/features/akn-document/services/merge-contributions.service';
import { PageModeService } from '@/features/akn-document/services/page-mode.service';
import { RevisionPaneGroupComponent } from './revision-pane-group.component';

describe('RevisionPaneGroupComponent', () => {
  let component: RevisionPaneGroupComponent;
  let fixture: ComponentFixture<RevisionPaneGroupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RevisionPaneGroupComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['acceptContribution', 'rejectContribution']) },
        {
          provide: MergeContributionsService,
          useValue: jasmine.createSpyObj('MergeContributionsService', ['mergeContributions', 'setStatusFeedbackToBeSent'], {
            feedbackToBeSent$: new Subject(),
          }),
        },
        { provide: PageModeService, useValue: jasmine.createSpyObj('PageModeService', ['getPageMode']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RevisionPaneGroupComponent);
    component = fixture.componentInstance;
    component.contribution = {
      checkinCommentVO: { checkinElement: null, title: 'Test', description: '' },
      versionNumber: { major: 1, intermediate: 0, minor: 0 },
      contributionCreator: 'user',
      greyed: false,
    } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

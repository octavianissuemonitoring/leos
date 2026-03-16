import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { MergeContributionsService } from '@/features/akn-document/services/merge-contributions.service';
import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { LeosLegacyService } from '@/features/leos-legacy/services/leos-legacy.service';
import { AnnotateService } from '@/shared/services/annotate.service';
import { DocumentService } from '@/shared/services/document.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalMilestonesService } from '@/shared/services/proposal-milestones.service';
import { DocumentAnnotationsComponent } from './document-annotations.component';

describe('DocumentAnnotationsComponent', () => {
  let component: DocumentAnnotationsComponent;
  let fixture: ComponentFixture<DocumentAnnotationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentAnnotationsComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['getAnnotations', 'setAnnotationGetter', 'setAnnotationsReadOnlySetter', 'setRefreshAnnotateCall'], {
          documentView$: new Subject(),
          reloadTrigger$: new Subject(),
        }) },
        { provide: AnnotateService, useValue: jasmine.createSpyObj('AnnotateService', ['init', 'destroy']) },
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: CKEditorService, useValue: { init: jasmine.createSpy('init'), openState$: new Subject() } },
        { provide: MergeContributionsService, useValue: jasmine.createSpyObj('MergeContributionsService', ['init']) },
        { provide: LeosLegacyService, useValue: { require$: new Subject() } },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: ProposalMilestonesService, useValue: jasmine.createSpyObj('ProposalMilestonesService', ['init']) },
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService', ['init']) },
        { provide: DOCUMENT, useValue: document },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentAnnotationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

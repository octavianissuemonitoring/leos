import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { Subject } from 'rxjs';

import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { MergeContributionsService } from '@/features/akn-document/services/merge-contributions.service';
import { TrackChangesActionsService } from '@/features/akn-document/services/track-changes-actions.service';
import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { DocumentService } from '@/shared/services/document.service';
import { EnvironmentService } from '@/shared/services/enviroment.service';
import { ProposalMilestonesService } from '@/shared/services/proposal-milestones.service';
import { ZoombarService } from '@/shared/services/zoombar.service';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { LoadingService } from '@/shared/services/loading.service';
import { DocumentComponent } from './document.component';

describe('AnnexDocumentComponent', () => {
  let component: DocumentComponent;
  let fixture: ComponentFixture<DocumentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['loadDocument', 'setIsEditorOpen'], { documentType: 'bill' }) },
        { provide: CKEditorService, useValue: jasmine.createSpyObj('CKEditorService', ['init', 'destroy']) },
        { provide: TrackChangesActionsService, useValue: jasmine.createSpyObj('TrackChangesActionsService', ['init']) },
        { provide: TableOfContentService, useValue: jasmine.createSpyObj('TableOfContentService', ['getToc']) },
        { provide: CoEditionServiceWS, useValue: jasmine.createSpyObj('CoEditionServiceWS', ['connect']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: DOCUMENT, useValue: document },
        { provide: EnvironmentService, useValue: jasmine.createSpyObj('EnvironmentService', ['isCouncil', 'getEnvironment']) },
        { provide: MergeContributionsService, useValue: jasmine.createSpyObj('MergeContributionsService', ['getContributions']) },
        { provide: ProposalMilestonesService, useValue: { requestStoredDocumentAnnotations$: new Subject() } },
        { provide: ZoombarService, useValue: { getZoomLevel: jasmine.createSpy('getZoomLevel').and.returnValue(1), zoomChange: new Subject() } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { EuiBreadcrumbService } from '@eui/components/layout';
import { EuiGrowlService } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { DOCUMENT_ACTIONS_SERVICE } from '@/features/akn-document/services/document-actions.token';
import { BlockDocumentEditorService } from '@/features/akn-document/services/block-document-editor.service';
import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { PageModeService } from '@/features/akn-document/services/page-mode.service';
import { SyncDocumentScrollService } from '@/features/akn-document/services/sync-document-scroll.service';
import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { TableOfContentEditService } from '@/features/akn-document/services/table-of-content-edit.service';
import { VersionCompareService } from '@/features/akn-document/services/version-compare.service';
import { ViewVersionService } from '@/features/akn-document/services/view-version.service';
import { MergeContributionsService } from '@/features/akn-document/services/merge-contributions.service';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { DocumentService } from '@/shared/services/document.service';
import { DomService } from '@/shared/services/dom.service';
import { EnvironmentService } from '@/shared/services/enviroment.service';
import { LeosLightService } from '@/shared/services/leos-light.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalMilestonesService } from '@/shared/services/proposal-milestones.service';
import { DocumentEditorComponent } from './document-editor.component';

describe('DocumentEditorComponent', () => {
  let component: DocumentEditorComponent;
  let fixture: ComponentFixture<DocumentEditorComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentEditorComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['reloadDocument', 'setDocumentRefAndCategory', 'setIsEditorOpen', 'updateElementContent'], { documentView$: new Subject(), refreshConnectors$: new Subject() }) },
        { provide: BlockDocumentEditorService, useValue: jasmine.createSpyObj('BlockDocumentEditorService', ['init']) },
        { provide: DomService, useValue: jasmine.createSpyObj('DomService', ['setDynamicStyle']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
        { provide: ActivatedRoute, useValue: { params: new Subject(), data: new Subject(), queryParams: new Subject() } },
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: CoEditionServiceWS, useValue: { forceReloadBS: new Subject(), setPresenterId: jasmine.createSpy(), setShouldReloadAfterUpdate: jasmine.createSpy(), removeDocumentCoEditInfo: jasmine.createSpy(), removeSession: jasmine.createSpy() } },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
        { provide: EuiBreadcrumbService, useValue: jasmine.createSpyObj('EuiBreadcrumbService', ['setBreadcrumbs']) },
        { provide: EnvironmentService, useValue: jasmine.createSpyObj('EnvironmentService', ['isCouncil', 'getEnvironment']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: TableOfContentService, useValue: { isTocLoading$: new Subject(), setDocumentRefAndCategory: jasmine.createSpy('setDocumentRefAndCategory'), getCurrentTocItems: jasmine.createSpy('getCurrentTocItems').and.returnValue([]), setIsEditMode: jasmine.createSpy('setIsEditMode') } },
        { provide: TableOfContentEditService, useValue: jasmine.createSpyObj('TableOfContentEditService', ['saveToc']) },
        { provide: CKEditorService, useValue: { init: jasmine.createSpy('init'), openState$: new Subject(), destroyDocumentEditor: jasmine.createSpy('destroyDocumentEditor') } },
        { provide: SyncDocumentScrollService, useValue: jasmine.createSpyObj('SyncDocumentScrollService', ['init', 'setSyncScroll']) },
        { provide: DOCUMENT_ACTIONS_SERVICE, useValue: jasmine.createSpyObj('DocumentActionsService', ['getActions', 'resetDocumentActions']) },
        { provide: VersionCompareService, useValue: jasmine.createSpyObj('VersionCompareService', ['init', 'closeVersionComparisonView']) },
        { provide: ViewVersionService, useValue: jasmine.createSpyObj('ViewVersionService', ['init', 'closeVersionView']) },
        { provide: PageModeService, useValue: { pageMode$: new Subject(), getPageMode: jasmine.createSpy('getPageMode'), setPageMode: jasmine.createSpy('setPageMode') } },
        { provide: MergeContributionsService, useValue: jasmine.createSpyObj('MergeContributionsService', ['init', 'getContributions', 'closeContributionMergeView', 'handleContributionSelectCount', 'setContributionViewAndMergeCollapsed']) },
        { provide: ProposalMilestonesService, useValue: jasmine.createSpyObj('ProposalMilestonesService', ['init']) },
        { provide: LeosLightService, useValue: jasmine.createSpyObj('LeosLightService', ['init']) },
        { provide: DOCUMENT, useValue: document },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentEditorComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

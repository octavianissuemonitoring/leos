import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { DocumentService } from '@/shared/services/document.service';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { ValidateTocService } from '@/features/akn-document/services/validate-node-drop.service';
import { TableOfContentEditService } from '@/features/akn-document/services/table-of-content-edit.service';
import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { TocInlineEditMenuService } from '@/features/akn-document/services/toc-inline-edit-menu.service';
import { DocumentTocComponent } from './document-toc.component';

describe('DocumentTocComponent', () => {
  let component: DocumentTocComponent;
  let fixture: ComponentFixture<DocumentTocComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentTocComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['reloadDocument'], { documentConfig$: new Subject() }) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: CoEditionServiceWS, useValue: { forceReloadBS: new Subject() } },
        { provide: ValidateTocService, useValue: jasmine.createSpyObj('ValidateTocService', ['validateNodeDrop']) },
        { provide: TableOfContentEditService, useValue: jasmine.createSpyObj('TableOfContentEditService', ['saveToc']) },
        { provide: TableOfContentService, useValue: { selectedNode$: new Subject(), isTocDraft$: new Subject(), isEditMode$: new Subject(), getCurrentTocItems: jasmine.createSpy('getCurrentTocItems').and.returnValue([]) } },
        { provide: TocInlineEditMenuService, useValue: jasmine.createSpyObj('TocInlineEditMenuService', ['getMenuItems']) },
        { provide: DOCUMENT, useValue: document },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentTocComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

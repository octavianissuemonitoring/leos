import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { AppConfigService } from '@/core/services/app-config.service';
import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { DocumentActionsDropdownComponent } from './document-actions-dropdown.component';

describe('AnnexActionsDropdownComponent', () => {
  let component: DocumentActionsDropdownComponent;
  let fixture: ComponentFixture<DocumentActionsDropdownComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentActionsDropdownComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['updateTrackChangesStatus', 'toggleTrackChangesEnabled', 'renumberDocument'], { documentConfig$: jasmine.createSpyObj('Observable', ['subscribe']), permissions$: jasmine.createSpyObj('Observable', ['subscribe']) }) },
        { provide: CKEditorService, useValue: jasmine.createSpyObj('CKEditorService', ['changeSeeTrackChangesState', 'changeEnableTrackChangesState']) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: AppConfigService, useValue: jasmine.createSpyObj('AppConfigService', [], { config: jasmine.createSpyObj('Observable', ['subscribe', 'pipe']) }) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentActionsDropdownComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

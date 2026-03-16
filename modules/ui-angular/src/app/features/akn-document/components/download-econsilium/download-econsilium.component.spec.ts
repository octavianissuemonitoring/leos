import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { DIALOG_COMPONENT_CONFIG, EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { DocumentActionsService } from '@/features/akn-document/services/document-actions.service';
import { DownloadEconsiliumComponent } from './download-econsilium.component';

describe('DownloadEconsiliumComponent', () => {
  let component: DownloadEconsiliumComponent;
  let fixture: ComponentFixture<DownloadEconsiliumComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DownloadEconsiliumComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: {} },
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['downloadEConsilium']) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog', 'disableAcceptButton', 'enableAcceptButton']) },
        { provide: DocumentActionsService, useValue: jasmine.createSpyObj('DocumentActionsService', ['downloadEConsilium']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DownloadEconsiliumComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { DIALOG_COMPONENT_CONFIG } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { EuiAppShellService, EuiGrowlService } from '@eui/core';
import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { ImportService } from '@/features/akn-document/services/import.service';
import { ImportFromJournalComponent } from './import-from-journal.component';

describe('ImportFromJournalComponent', () => {
  let component: ImportFromJournalComponent;
  let fixture: ComponentFixture<ImportFromJournalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ImportFromJournalComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: {} },
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['importDocument']) },
        { provide: ImportService, useValue: jasmine.createSpyObj('ImportService', ['importFromJournal']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: EuiAppShellService, useValue: {} },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ImportFromJournalComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

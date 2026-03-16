import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { EuiAppShellService, EuiGrowlService } from '@eui/core';
import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { ImportService } from '@/features/akn-document/services/import.service';
import { LeosLegacyService } from '@/features/leos-legacy/services/leos-legacy.service';
import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { ImportFromJournalDialogComponent } from './import-from-journal-dialog.component';

describe('ImportFromJournalDialogComponent', () => {
  let component: ImportFromJournalDialogComponent;
  let fixture: ComponentFixture<ImportFromJournalDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ImportFromJournalDialogComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['importDocument']) },
        { provide: ImportService, useValue: jasmine.createSpyObj('ImportService', ['importFromJournal']) },
        { provide: LeosLegacyService, useValue: jasmine.createSpyObj('LeosLegacyService', ['loadDocument']) },
        { provide: TableOfContentService, useValue: jasmine.createSpyObj('TableOfContentService', ['getToc']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: EuiAppShellService, useValue: {} },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ImportFromJournalDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

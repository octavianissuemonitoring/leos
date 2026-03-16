import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { SaveVersionDialogComponent } from './save-version-dialog.component';

describe('SaveVersionDialogComponent', () => {
  let component: SaveVersionDialogComponent;
  let fixture: ComponentFixture<SaveVersionDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SaveVersionDialogComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['saveVersion']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(SaveVersionDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

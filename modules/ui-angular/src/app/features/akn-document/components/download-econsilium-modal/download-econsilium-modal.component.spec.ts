import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';

import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { DownloadEconsiliumModalComponent } from './download-econsilium-modal.component';

describe('ExportEconsiliumModalComponent', () => {
  let component: DownloadEconsiliumModalComponent;
  let fixture: ComponentFixture<DownloadEconsiliumModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DownloadEconsiliumModalComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['downloadEConsilium']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DownloadEconsiliumModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

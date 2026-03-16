import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { StoreModule } from '@ngrx/store';
import { of } from 'rxjs';

import { TranslateModule } from '@ngx-translate/core';

import { AppConfigService } from '@/core/services/app-config.service';
import { DomService } from '@/shared/services/dom.service';
import { MilestoneViewConnectorsService } from '@/shared/services/milestone-view-connectors.service';
import { LoadingService } from '@/shared/services/loading.service';
import { AknDocumentComponent } from './akn-document.component';

describe('AknDocumentComponent', () => {
  let component: AknDocumentComponent;
  let fixture: ComponentFixture<AknDocumentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AknDocumentComponent],
      imports: [HttpClientTestingModule, StoreModule.forRoot({}), TranslateModule.forRoot()],
      providers: [
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: AppConfigService, useValue: { config: of({ mappingUrl: '' }) } },
        { provide: DomService, useValue: jasmine.createSpyObj('DomService', ['setDynamicStyle']) },
        { provide: MilestoneViewConnectorsService, useValue: jasmine.createSpyObj('MilestoneViewConnectorsService', ['destroyExtensions', 'init']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(AknDocumentComponent);
    component = fixture.componentInstance;
    component.documentType = 'bill';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

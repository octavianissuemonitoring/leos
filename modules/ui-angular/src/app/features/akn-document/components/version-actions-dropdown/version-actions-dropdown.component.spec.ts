import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { of } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { DOCUMENT_ACTIONS_SERVICE } from '@/features/akn-document/services/document-actions.token';
import { ViewVersionService } from '@/features/akn-document/services/view-version.service';
import { LoadingService } from '@/shared/services/loading.service';
import { DocumentService } from '@/shared/services/document.service';
import { VersionActionsDropdownComponent } from './version-actions-dropdown.component';

describe('VersionActionsDropdownComponent', () => {
  let component: VersionActionsDropdownComponent;
  let fixture: ComponentFixture<VersionActionsDropdownComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [VersionActionsDropdownComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['checkVersion', 'versionRevert', 'archiveVersion', 'reloadDocument', 'reloadView', 'changeBaseVersion', 'resetZoomValues']) },
        { provide: AppConfigService, useValue: { config: of({ userAppPermissions: [] }) } },
        { provide: DOCUMENT_ACTIONS_SERVICE, useValue: jasmine.createSpyObj('DocumentActionsService', ['handleOpenEditor']) },
        { provide: ViewVersionService, useValue: jasmine.createSpyObj('ViewVersionService', ['setVersionIdToView']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(VersionActionsDropdownComponent);
    component = fixture.componentInstance;
    component.version = { mostRecentVersion: true, cmisVersionNumber: '1.0', documentId: '1' } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

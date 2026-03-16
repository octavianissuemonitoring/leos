import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';

import { TranslateModule } from '@ngx-translate/core';

import { DocumentService } from '@/shared/services/document.service';
import { VersionCompareService } from '@/features/akn-document/services/version-compare.service';
import { VersionsPaneGroupComponent } from './versions-pane-group.component';

describe('VersionsPaneGroupComponent', () => {
  let component: VersionsPaneGroupComponent;
  let fixture: ComponentFixture<VersionsPaneGroupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [VersionsPaneGroupComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        {
          provide: DocumentService,
          useValue: jasmine.createSpyObj('DocumentService', ['setVersionSearchResultsIsEmpty'], {
            versionFilter$: new Subject(),
            versionSearchResults$: new Subject(),
            recentChanges$: new Subject(),
          }),
        },
        { provide: VersionCompareService, useValue: jasmine.createSpyObj('VersionCompareService', ['getVersionCompareIds', 'setVersionCompareIds']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(VersionsPaneGroupComponent);
    component = fixture.componentInstance;
    component.subVersions = [];
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

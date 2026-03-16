import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { VersionCompareService } from '@/features/akn-document/services/version-compare.service';
import { SearchVersionsPaneComponent } from './search-versions-pane.component';

describe('SearchVersionsPaneComponent', () => {
  let component: SearchVersionsPaneComponent;
  let fixture: ComponentFixture<SearchVersionsPaneComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SearchVersionsPaneComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        {
          provide: VersionCompareService,
          useValue: jasmine.createSpyObj('VersionCompareService', {
            compareVersions: undefined,
            getVersionCompareIds: [],
            setVersionCompareIds: undefined,
          }),
        },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(SearchVersionsPaneComponent);
    component = fixture.componentInstance;
    component.version = {
      versionType: 'INTERMEDIATE',
      cmisVersionNumber: '1.1',
      checkinCommentVO: { checkinElement: null, title: 'Test', description: '' },
      updatedDate: '2024-01-01',
      createdBy: 'user',
      versionNumber: { major: 1, intermediate: 0, minor: 0 },
    } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

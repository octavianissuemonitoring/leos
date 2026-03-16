import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { DocumentService } from '@/shared/services/document.service';
import { VersionsPaneComponent } from './versions-pane.component';

describe('VersionsPaneComponent', () => {
  let component: VersionsPaneComponent;
  let fixture: ComponentFixture<VersionsPaneComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      declarations: [VersionsPaneComponent],
      providers: [
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['loadVersions'], { documentView$: new Subject() }) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(VersionsPaneComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

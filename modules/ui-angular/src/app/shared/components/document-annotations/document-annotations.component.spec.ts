import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { DocumentAnnotationsComponent } from './document-annotations.component';

describe('DocumentAnnotationsComponent', () => {
  let component: DocumentAnnotationsComponent;
  let fixture: ComponentFixture<DocumentAnnotationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentAnnotationsComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentAnnotationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

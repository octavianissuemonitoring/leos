import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';

import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { EnvironmentService } from '@/shared/services/enviroment.service';
import { TocEditorComponent } from './toc-editor.component';

describe('TocEditorComponent', () => {
  let component: TocEditorComponent;
  let fixture: ComponentFixture<TocEditorComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TocEditorComponent],
      imports: [FormsModule, ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: TableOfContentService, useValue: jasmine.createSpyObj('TableOfContentService', ['getToc', 'saveToc']) },
        { provide: EnvironmentService, useValue: jasmine.createSpyObj('EnvironmentService', ['isCouncil', 'getEnvironment']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(TocEditorComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

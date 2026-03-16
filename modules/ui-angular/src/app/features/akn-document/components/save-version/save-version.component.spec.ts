import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { DIALOG_COMPONENT_CONFIG, EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { SaveVersionComponent } from './save-version.component';

describe('SaveVersionComponent', () => {
  let component: SaveVersionComponent;
  let fixture: ComponentFixture<SaveVersionComponent>;

  beforeEach(async () => {
    const saveForm = new FormGroup({
      description: new FormControl(''),
      title: new FormControl(''),
    });

    await TestBed.configureTestingModule({
      declarations: [SaveVersionComponent],
      imports: [ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: { closeDialog: () => {}, saveForm } },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['disableAcceptButton', 'enableAcceptButton', 'openDialog']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(SaveVersionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

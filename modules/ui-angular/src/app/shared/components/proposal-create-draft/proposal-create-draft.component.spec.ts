import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { DIALOG_COMPONENT_CONFIG } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';

import { ProposalCreateDraftComponent } from './proposal-create-draft.component';

describe('ProposalCreateDraftComponent', () => {
  let component: ProposalCreateDraftComponent;
  let fixture: ComponentFixture<ProposalCreateDraftComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalCreateDraftComponent],
      imports: [ReactiveFormsModule, HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: { closeDialog: () => {} } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalCreateDraftComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

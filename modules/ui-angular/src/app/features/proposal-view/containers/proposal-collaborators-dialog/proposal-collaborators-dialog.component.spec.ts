import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalCollaboratorsDialogComponent } from './proposal-collaborators-dialog.component';

describe('ProposalCollaboratorsDialogComponent', () => {
  let component: ProposalCollaboratorsDialogComponent;
  let fixture: ComponentFixture<ProposalCollaboratorsDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalCollaboratorsDialogComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated', 'searchUsers'],
          { permissions$: new Subject(), collaborators$: new Subject() }) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalCollaboratorsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

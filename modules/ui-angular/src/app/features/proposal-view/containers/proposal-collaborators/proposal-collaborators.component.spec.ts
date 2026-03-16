import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalCollaboratorsComponent } from './proposal-collaborators.component';

describe('ProposalCollaboratorsComponent', () => {
  let component: ProposalCollaboratorsComponent;
  let fixture: ComponentFixture<ProposalCollaboratorsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalCollaboratorsComponent],
      imports: [ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated', 'hasPermissions'],
          { permissions$: new Subject(), collaborators$: new Subject() }) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalCollaboratorsComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

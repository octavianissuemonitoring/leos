import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalFilterHomeComponent } from './proposal-filter-home.component';

describe('ProposalFilterHomeComponent', () => {
  let component: ProposalFilterHomeComponent;
  let fixture: ComponentFixture<ProposalFilterHomeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalFilterHomeComponent],
      imports: [FormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: ProposalService, useValue: jasmine.createSpyObj('ProposalService', ['setFilters', 'setSortOrder']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalFilterHomeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

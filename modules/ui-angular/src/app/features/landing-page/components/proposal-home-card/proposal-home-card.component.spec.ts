import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { BehaviorSubject } from 'rxjs';

import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalHomeCardComponent } from './proposal-home-card.component';

describe('LandingPageCardComponent', () => {
  let component: ProposalHomeCardComponent;
  let fixture: ComponentFixture<ProposalHomeCardComponent>;

  beforeEach(async () => {
    const proposalServiceMock = {
      totalResults$: new BehaviorSubject(0),
      filters$: new BehaviorSubject({}),
      page$: new BehaviorSubject(0),
      limit$: new BehaviorSubject(10),
      sortOrder$: new BehaviorSubject(true),
      setLimit: jasmine.createSpy('setLimit'),
      setPage: jasmine.createSpy('setPage'),
      setSortOrder: jasmine.createSpy('setSortOrder'),
    };

    await TestBed.configureTestingModule({
      declarations: [ProposalHomeCardComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: ProposalService, useValue: proposalServiceMock },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate'], { events: new BehaviorSubject(null) }) },
        { provide: ActivatedRoute, useValue: { queryParams: new BehaviorSubject({}) } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalHomeCardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

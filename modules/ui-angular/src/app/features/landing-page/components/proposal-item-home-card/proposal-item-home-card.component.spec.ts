import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { LandingPageService } from '../../services/landing-page.service';
import { ProposalItemHomeCardComponent } from './proposal-item-home-card.component';

describe('LandingPageCardComponent', () => {
  let component: ProposalItemHomeCardComponent;
  let fixture: ComponentFixture<ProposalItemHomeCardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalItemHomeCardComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: LandingPageService, useValue: jasmine.createSpyObj('LandingPageService', ['getProposalByRef']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalItemHomeCardComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

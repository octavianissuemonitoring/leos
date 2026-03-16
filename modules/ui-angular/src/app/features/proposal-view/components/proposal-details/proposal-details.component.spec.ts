import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalDetailsComponent } from './proposal-details.component';
import { EuiGrowlService } from '@eui/core';

describe('ProposalDetailsComponent', () => {
  let component: ProposalDetailsComponent;
  let fixture: ComponentFixture<ProposalDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      declarations: [ProposalDetailsComponent],
      providers: [
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated', 'saveProposalDetails'],
          { permissions$: new Subject(), milestones$: new Subject(), proposalDetailsRefreshedBS: new Subject() }) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalDetailsComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

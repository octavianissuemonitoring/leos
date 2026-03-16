import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalMilestonesService } from '@/shared/services/proposal-milestones.service';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { EuiGrowlService } from '@eui/core';
import { ProposalMilestonesComponent } from './proposal-milestones.component';

describe('ProposalMilestonesComponent', () => {
  let component: ProposalMilestonesComponent;
  let fixture: ComponentFixture<ProposalMilestonesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalMilestonesComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated'],
          { permissions$: new Subject(), milestones$: new Subject() }) },
        { provide: ProposalMilestonesService, useValue: jasmine.createSpyObj('ProposalMilestonesService', ['createMilestone']) },
        { provide: EuiDialogService, useValue: jasmine.createSpyObj('EuiDialogService', ['openDialog']) },
        { provide: EuiGrowlService, useValue: jasmine.createSpyObj('EuiGrowlService', ['growl']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalMilestonesComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

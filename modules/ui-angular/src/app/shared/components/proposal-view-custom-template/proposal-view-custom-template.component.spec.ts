import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalViewCustomTemplateComponent } from './proposal-view-custom-template.component';

describe('ProposalViewCustomTemplateComponent', () => {
  let component: ProposalViewCustomTemplateComponent;
  let fixture: ComponentFixture<ProposalViewCustomTemplateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProposalViewCustomTemplateComponent],
      providers: [
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['loadCustomTemplateCatalog'], {
            customTemplateCatalog$: of([]),
          }),
        },
        {
          provide: ProposalDetailsService,
          useValue: jasmine.createSpyObj('ProposalDetailsService', ['getDetails']),
        },
        {
          provide: AppConfigService,
          useValue: { config: of({ user: { defaultEntity: { organizationName: 'EC' } }, userAppPermissions: [] }) },
        },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalViewCustomTemplateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

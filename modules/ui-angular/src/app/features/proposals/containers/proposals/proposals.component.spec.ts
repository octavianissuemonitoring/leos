import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { EuiBreadcrumbService } from '@eui/components/layout';
import { TranslateModule } from '@ngx-translate/core';
import { GLOBAL_CONFIG_TOKEN } from '@eui/core';
import { BehaviorSubject, Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { CreateProposalService } from '@/shared/services/create-proposal.service';
import { EnvironmentService } from '@/shared/services/enviroment.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalsComponent } from './proposals.component';

describe('ProposalsComponent', () => {
  let component: ProposalsComponent;
  let fixture: ComponentFixture<ProposalsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalsComponent],
      imports: [HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['setFilters', 'setSortOrder', 'setPage', 'setLimit'], {
            filters$: new BehaviorSubject({}),
            page$: new BehaviorSubject(0),
            limit$: new BehaviorSubject(10),
            proposals$: new BehaviorSubject([]),
            totalResults$: new BehaviorSubject(0),
            sortOrder$: new BehaviorSubject(true),
          }),
        },
        { provide: AppConfigService, useValue: { config: new Subject() } },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
        { provide: ActivatedRoute, useValue: { queryParamMap: new Subject(), queryParams: new Subject() } },
        { provide: EuiBreadcrumbService, useValue: jasmine.createSpyObj('EuiBreadcrumbService', ['setBreadcrumbs']) },
        { provide: CreateProposalService, useValue: jasmine.createSpyObj('CreateProposalService', ['createProposal']) },
        { provide: EnvironmentService, useValue: jasmine.createSpyObj('EnvironmentService', ['isCouncil', 'getEnvironment', 'getInstanceName']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: GLOBAL_CONFIG_TOKEN, useValue: { i18n: { i18nService: { defaultLanguage: 'en', languages: ['en'] }, i18nLoader: { i18nFolders: [] } }, user: { defaultUserPreferences: { lang: 'en' } } } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalsComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

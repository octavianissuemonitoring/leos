import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { GLOBAL_CONFIG_TOKEN } from '@eui/core';
import { TranslateModule } from '@ngx-translate/core';
import { of, Subject } from 'rxjs';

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
      imports: [ProposalViewCustomTemplateComponent, HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['loadCustomTemplateCatalog'], {
            customTemplateCatalog$: of([]),
          }),
        },
        {
          provide: ProposalDetailsService,
          useValue: jasmine.createSpyObj('ProposalDetailsService', { getDetails: undefined, getAllOrganizations: of([]) }, {
            permissions$: new Subject(),
          }),
        },
        {
          provide: AppConfigService,
          useValue: { config: of({ user: { defaultEntity: { organizationName: 'EC' } }, userAppPermissions: [] }) },
        },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
        { provide: GLOBAL_CONFIG_TOKEN, useValue: { i18n: { i18nService: { defaultLanguage: 'en', languages: ['en'] }, i18nLoader: { i18nFolders: [] } }, user: { defaultUserPreferences: { lang: 'en' } } } },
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

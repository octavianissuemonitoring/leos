import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DIALOG_COMPONENT_CONFIG } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';

import { EnvironmentService } from '@/shared/services/enviroment.service';
import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalUploadWizardComponent } from './proposal-upload-wizard.component';

describe('ProposalUploadWizardComponent', () => {
  let component: ProposalUploadWizardComponent;
  let fixture: ComponentFixture<ProposalUploadWizardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalUploadWizardComponent],
      imports: [HttpClientTestingModule, ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: {} },
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['uploadProposal', 'getCatalog'], {
            templateCatalog$: of([]),
          }),
        },
        { provide: EnvironmentService, useValue: jasmine.createSpyObj('EnvironmentService', ['getEnvironment', 'isCouncil', 'getInstanceName']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalUploadWizardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

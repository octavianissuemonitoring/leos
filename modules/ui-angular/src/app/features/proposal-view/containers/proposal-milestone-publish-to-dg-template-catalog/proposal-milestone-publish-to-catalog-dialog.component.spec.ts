import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { of, Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalMilestonePublishToCatalogDialogComponent } from './proposal-milestone-publish-to-catalog-dialog.component';

describe('ProposalMilestonePublishToCatalogDialogComponent', () => {
  let component: ProposalMilestonePublishToCatalogDialogComponent;
  let fixture: ComponentFixture<ProposalMilestonePublishToCatalogDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalMilestonePublishToCatalogDialogComponent],
      imports: [ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          { publishTemplateToDgCatalog: undefined, getAllOrganizations: of([]) }) },
        { provide: AppConfigService, useValue: { config: new Subject() } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalMilestonePublishToCatalogDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

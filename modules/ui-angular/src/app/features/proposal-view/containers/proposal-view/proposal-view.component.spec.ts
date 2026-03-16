import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { DocumentService } from '@/shared/services/document.service';
import { EuiAppShellService } from '@eui/core';
import { EuiBreadcrumbService } from '@eui/components/layout';
import { ProposalViewComponent } from './proposal-view.component';

describe('ProposalDetailsComponent', () => {
  let component: ProposalViewComponent;
  let fixture: ComponentFixture<ProposalViewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalViewComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: EuiAppShellService, useValue: {} },
        { provide: ActivatedRoute, useValue: { queryParams: new Subject(), params: new Subject() } },
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getProposalDetails', 'getTranslated'],
          { permissions$: new Subject(), proposalDetailsRefreshedBS: { asObservable: () => new Subject() } }) },
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['loadDocument']) },
        { provide: EuiBreadcrumbService, useValue: jasmine.createSpyObj('EuiBreadcrumbService', ['setBreadcrumb']) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalViewComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

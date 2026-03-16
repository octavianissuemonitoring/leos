import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { DIALOG_COMPONENT_CONFIG } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { BehaviorSubject, of } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { LoadingService } from '@/shared/services/loading.service';
import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalCreateDraftComponent } from './proposal-create-draft.component';

describe('ProposalCreateDraftComponent', () => {
  let component: ProposalCreateDraftComponent;
  let fixture: ComponentFixture<ProposalCreateDraftComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalCreateDraftComponent],
      imports: [ReactiveFormsModule, HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: { closeDialog: () => {} } },
        { provide: ProposalService, useValue: jasmine.createSpyObj('ProposalService', ['createDraft', 'getCatalog'], { templateCatalog$: of([]) }) },
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService', ['createDraft']) },
        { provide: LoadingService, useValue: jasmine.createSpyObj('LoadingService', ['setLoading']) },
        { provide: Router, useValue: jasmine.createSpyObj('Router', ['navigate']) },
        { provide: ActivatedRoute, useValue: { queryParams: new BehaviorSubject({}) } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalCreateDraftComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

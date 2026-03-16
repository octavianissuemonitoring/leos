import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalsFiltersComponent } from './proposals-filters.component';

describe('ProposalsFiltersComponent', () => {
  let component: ProposalsFiltersComponent;
  let fixture: ComponentFixture<ProposalsFiltersComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalsFiltersComponent],
      imports: [ReactiveFormsModule, TranslateModule.forRoot(), StoreModule.forRoot({})],
      providers: [
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['setFilters'], {
            templateCatalog$: new Subject(),
            filters$: new Subject(),
          }),
        },
        { provide: AppConfigService, useValue: { config: new Subject() } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalsFiltersComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

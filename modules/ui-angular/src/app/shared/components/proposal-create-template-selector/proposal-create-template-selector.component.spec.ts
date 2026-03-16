import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';

import { ProposalService } from '@/shared/services/proposal.service';
import { ProposalCreateTemplateSelectorComponent } from './proposal-create-template-selector.component';

describe('ProposalCreateTemplateSelectorComponent', () => {
  let component: ProposalCreateTemplateSelectorComponent;
  let fixture: ComponentFixture<ProposalCreateTemplateSelectorComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalCreateTemplateSelectorComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        {
          provide: ProposalService,
          useValue: jasmine.createSpyObj('ProposalService', ['getCatalog'], {
            templateCatalog$: of([]),
            customTemplateCatalog$: of([]),
          }),
        },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalCreateTemplateSelectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

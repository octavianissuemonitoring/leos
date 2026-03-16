import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { ProposalDetailsService } from '@/features/proposal-view/services/proposal-details.service';
import { ProposalMilestoneSendCopyDialogComponent } from './proposal-milestone-send-copy-dialog.component';

describe('ProposalMilestoneSendCopyDialogComponent', () => {
  let component: ProposalMilestoneSendCopyDialogComponent;
  let fixture: ComponentFixture<ProposalMilestoneSendCopyDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalMilestoneSendCopyDialogComponent],
      imports: [ReactiveFormsModule, TranslateModule.forRoot()],
      providers: [
        { provide: ProposalDetailsService, useValue: jasmine.createSpyObj('ProposalDetailsService',
          ['getTranslated', 'sendMilestoneCopy'],
          { permissions$: new Subject(), collaborators$: new Subject(), userAutocompleteData$: new Subject() }) },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalMilestoneSendCopyDialogComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

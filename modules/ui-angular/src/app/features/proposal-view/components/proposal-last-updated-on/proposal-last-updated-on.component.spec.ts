import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { ProposalLastUpdatedOnComponent } from './proposal-last-updated-on.component';

describe('ProposalLastUpdatedOnComponent', () => {
  let component: ProposalLastUpdatedOnComponent;
  let fixture: ComponentFixture<ProposalLastUpdatedOnComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalLastUpdatedOnComponent],
      imports: [TranslateModule.forRoot()],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalLastUpdatedOnComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

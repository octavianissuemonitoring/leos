import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { ProposalItemComponent } from './proposal-item.component';

describe('ProposalItemComponent', () => {
  let component: ProposalItemComponent;
  let fixture: ComponentFixture<ProposalItemComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProposalItemComponent],
      imports: [TranslateModule.forRoot()],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(ProposalItemComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

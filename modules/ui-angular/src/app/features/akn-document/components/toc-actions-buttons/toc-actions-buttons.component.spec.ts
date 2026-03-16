import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { TocActionsButtonsComponent } from './toc-actions-buttons.component';

describe('TocActionsButtonsComponent', () => {
  let component: TocActionsButtonsComponent;
  let fixture: ComponentFixture<TocActionsButtonsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TocActionsButtonsComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: DOCUMENT, useValue: document },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(TocActionsButtonsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

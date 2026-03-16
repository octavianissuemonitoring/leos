import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';

import { MilestoneAnnotationWarningModalComponent } from './milestone-annotation-warning-modal.component';

describe('MilestoneAnnotationWarningModalComponent', () => {
  let component: MilestoneAnnotationWarningModalComponent;
  let fixture: ComponentFixture<MilestoneAnnotationWarningModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MilestoneAnnotationWarningModalComponent],
      imports: [TranslateModule.forRoot()],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(MilestoneAnnotationWarningModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

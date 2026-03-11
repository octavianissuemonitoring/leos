import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AiAnnotationsComponent } from './ai-annotations.component';

describe('DocumentAnnotationsComponent', () => {
  let component: AiAnnotationsComponent;
  let fixture: ComponentFixture<AiAnnotationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AiAnnotationsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AiAnnotationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

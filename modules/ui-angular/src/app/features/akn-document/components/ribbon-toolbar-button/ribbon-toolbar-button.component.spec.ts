import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RibbonToolbarButtonComponent } from './ribbon-toolbar-button.component';

describe('RibbonToolbarButtonComponent', () => {
  let component: RibbonToolbarButtonComponent;
  let fixture: ComponentFixture<RibbonToolbarButtonComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RibbonToolbarButtonComponent],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RibbonToolbarButtonComponent);
    component = fixture.componentInstance;
    component.item = { disabled: false, label: '', visible: true } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

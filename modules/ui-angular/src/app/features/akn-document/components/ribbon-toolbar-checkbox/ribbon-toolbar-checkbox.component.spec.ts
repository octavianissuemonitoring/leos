import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RibbonToolbarCheckboxComponent } from './ribbon-toolbar-checkbox.component';

describe('RibbonToolbarCheckboxComponent', () => {
  let component: RibbonToolbarCheckboxComponent;
  let fixture: ComponentFixture<RibbonToolbarCheckboxComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RibbonToolbarCheckboxComponent],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RibbonToolbarCheckboxComponent);
    component = fixture.componentInstance;
    component.item = { disabled: false, label: '', visible: true } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RibbonToolbarDropdownComponent } from './ribbon-toolbar-dropdown.component';

describe('RibbonToolbarDropdownComponent', () => {
  let component: RibbonToolbarDropdownComponent;
  let fixture: ComponentFixture<RibbonToolbarDropdownComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RibbonToolbarDropdownComponent],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RibbonToolbarDropdownComponent);
    component = fixture.componentInstance;
    component.item = { disabled: false, label: '', visible: true } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

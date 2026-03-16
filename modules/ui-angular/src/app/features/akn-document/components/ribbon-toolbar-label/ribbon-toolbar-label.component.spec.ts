import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RibbonToolbarLabelComponent } from './ribbon-toolbar-label.component';

describe('RibbonToolbarLabelComponent', () => {
  let component: RibbonToolbarLabelComponent;
  let fixture: ComponentFixture<RibbonToolbarLabelComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ RibbonToolbarLabelComponent ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RibbonToolbarLabelComponent);
    component = fixture.componentInstance;
    component.item = { disabled: false, label: '', visible: true } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

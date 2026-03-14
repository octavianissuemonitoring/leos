/* tslint:disable:no-unused-variable */
import { DebugElement } from '@angular/core';
import { async, ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';

import {NotificationUploadComponent} from './notification-upload.component';

describe('NotificationUploadWizardComponent', () => {
  let component: NotificationUploadComponent;
  let fixture: ComponentFixture<NotificationUploadComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [NotificationUploadComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NotificationUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

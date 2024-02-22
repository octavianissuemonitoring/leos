/* tslint:disable:no-unused-variable */
import { async, ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { DebugElement } from '@angular/core';

import { LandingPageCard } from './ladning-page-card.component';

describe('LandingPageCardComponent', () => {
  let component: LandingPageCard;
  let fixture: ComponentFixture<LandingPageCard>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [LandingPageCard],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LandingPageCard);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

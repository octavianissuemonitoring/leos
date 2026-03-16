import { DOCUMENT } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';

import { DocumentService } from '@/shared/services/document.service';
import { DOCUMENT_ACTIONS_SERVICE } from '@/features/akn-document/services/document-actions.token';
import { RibbonToolbarContainerComponent } from './ribbon-toolbar-container.component';

describe('RibbonToolbarContainerComponent', () => {
  let component: RibbonToolbarContainerComponent;
  let fixture: ComponentFixture<RibbonToolbarContainerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RibbonToolbarContainerComponent],
      providers: [
        { provide: DOCUMENT_ACTIONS_SERVICE, useValue: jasmine.createSpyObj('DocumentActionsService', ['getActions'], { actions$: new Subject() }) },
        { provide: DocumentService, useValue: jasmine.createSpyObj('DocumentService', ['getDocument'], { documentView$: new Subject() }) },
        { provide: DOCUMENT, useValue: document },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(RibbonToolbarContainerComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

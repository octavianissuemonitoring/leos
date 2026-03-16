import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DIALOG_COMPONENT_CONFIG } from '@eui/components/eui-dialog';
import { TranslateModule } from '@ngx-translate/core';
import { StoreModule } from '@ngrx/store';
import { of } from 'rxjs';

import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { CoEditionDetectedDialogComponent } from './co-edition-detected-dialog.component';

describe('CoEditionDetectedDialogComponent', () => {
  let component: CoEditionDetectedDialogComponent;
  let fixture: ComponentFixture<CoEditionDetectedDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CoEditionDetectedDialogComponent],
      providers: [
        { provide: DIALOG_COMPONENT_CONFIG, useValue: {} },
        { provide: CoEditionServiceWS, useValue: { getDocCoEditionInfo: () => of({}) } },
      ],
      imports: [StoreModule.forRoot({}), TranslateModule.forRoot()],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(CoEditionDetectedDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

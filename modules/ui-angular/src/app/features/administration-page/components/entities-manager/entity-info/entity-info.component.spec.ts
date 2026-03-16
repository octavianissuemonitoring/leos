import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateModule } from '@ngx-translate/core';
import { Subject } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { LeosDialogService } from '@/shared/services/leos-dialog.service';
import { AdministrationService } from '@/shared/services/administration.service';
import { EntityInfoComponent } from './entity-info.component';

describe('EntityInfoComponent', () => {
  let component: EntityInfoComponent;
  let fixture: ComponentFixture<EntityInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EntityInfoComponent, TranslateModule.forRoot()],
      providers: [
        { provide: AdministrationService, useValue: jasmine.createSpyObj('AdministrationService', ['getUsers', 'getEntities', 'saveEntity', 'deleteEntity']) },
        { provide: LeosDialogService, useValue: jasmine.createSpyObj('LeosDialogService', ['openConfirmDialog']) },
        { provide: AppConfigService, useValue: { config: new Subject() } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EntityInfoComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

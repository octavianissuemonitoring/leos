import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';

import { TranslateModule } from '@ngx-translate/core';

import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { TocInlineEditMenuService } from '@/features/akn-document/services/toc-inline-edit-menu.service';
import { TocActionMenuComponent } from './toc-action-menu.component';

describe('TocActionMenuComponent', () => {
  let component: TocActionMenuComponent;
  let fixture: ComponentFixture<TocActionMenuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TocActionMenuComponent],
      imports: [TranslateModule.forRoot()],
      providers: [
        { provide: TocInlineEditMenuService, useValue: { items$: new Subject() } },
        { provide: TableOfContentService, useValue: { isEditMode$: new Subject(), getCurrentTocItems: jasmine.createSpy('getCurrentTocItems').and.returnValue([]) } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(TocActionMenuComponent);
    component = fixture.componentInstance;
    component.node = { tagName: 'article', deletable: true } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

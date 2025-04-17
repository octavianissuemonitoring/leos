import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  Input,
  OnDestroy,
  OnInit,
} from '@angular/core';
import { Observable, Subject, takeUntil } from 'rxjs';

import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import {TableOfContentItemVO, TocItem} from '@/shared/models/toc.model';

import { TocInlineEditMenuService } from '../../services/toc-inline-edit-menu.service';
import { DropdownModel } from '@/shared/dropdown.model';
import {getTocItemByAknTag} from "@/shared/utils/toc.utils";

@Component({
  selector: 'app-toc-action-menu',
  templateUrl: './toc-action-menu.component.html',
})
export class TocActionMenuComponent implements OnInit, OnDestroy {
  @Input() node: TableOfContentItemVO;
  @Input() blockMoveOrDelete: boolean;

  menuItems: DropdownModel[] = [];
  isEditMode: boolean;
  private destroy$ = new Subject<void>();

  constructor(
    private changeDetectorRef: ChangeDetectorRef,
    private tocInlineEditMenuService: TocInlineEditMenuService,
    public tocService: TableOfContentService,
  ) {}

  ngOnInit() {
     this.tocInlineEditMenuService.items$
       .pipe(takeUntil(this.destroy$))
       .subscribe((items) => {
         this.menuItems = items;
       });

    this.tocService.isEditMode$
      .pipe(takeUntil(this.destroy$))
      .subscribe((isEdit) => {
        this.isEditMode = isEdit;
        this.changeDetectorRef.markForCheck();
      });
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onMenuIconClick() {
    this.tocInlineEditMenuService.setTargetNode(this.node);
  }

  isDropDown() {
    const tocItem : TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), this.node.tagName);
    return this.isEditMode && tocItem.draggable && !tocItem.root && tocItem.deletable !== false && this.node.deletable !== false;
  }

}

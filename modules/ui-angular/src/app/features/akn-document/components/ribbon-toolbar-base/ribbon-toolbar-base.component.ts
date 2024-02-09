import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { Observable, Subject, takeUntil } from 'rxjs';

import { IRibbonToolbarItem } from '@/features/akn-document/models/document-actions.model';

@Component({
  selector: 'app-ribbon-toolbar-base',
  templateUrl: './ribbon-toolbar-base.component.html',
  styleUrls: ['./ribbon-toolbar-base.component.scss'],
})
export class RibbonToolbarBaseComponent<T extends IRibbonToolbarItem>
  implements OnInit, OnDestroy
{
  @Input() item: T;

  isItemDisabled = false;

  constructor() {}

  protected destroy$ = new Subject();

  ngOnInit(): void {
    this.initDisabled();
  }

  ngOnDestroy(): void {
    this.destroy$.next(null);
    this.destroy$.complete();
  }

  private initDisabled() {
    if (this.item.disabled === null) return;
    if (this.item.disabled instanceof Observable) {
      this.item.disabled
        .pipe(takeUntil(this.destroy$))
        .subscribe((disabled) => {
          console.log(`item with id ${this.item.id} is disabled: ${disabled}`);
          this.isItemDisabled = disabled;
        });
    } else {
      this.isItemDisabled = this.item.disabled;
    }
  }
}

import { Component, Input, OnInit, ViewChild } from '@angular/core';

import { RibbonToolbarBaseComponent } from '@/features/akn-document/components/ribbon-toolbar-base/ribbon-toolbar-base.component';
import { IRibbonToolbarDropdown } from '@/features/akn-document/models/document-actions.model';
import { IDropdownItem } from '@/shared/IDropdownItem';

@Component({
  selector: 'app-ribbon-toolbar-dropdown',
  templateUrl: './ribbon-toolbar-dropdown.component.html',
  styleUrls: ['./ribbon-toolbar-dropdown.component.scss'],
})
export class RibbonToolbarDropdownComponent
  extends RibbonToolbarBaseComponent<IRibbonToolbarDropdown>
  implements OnInit
{
  @Input() isOverflow = false;
  items = [];
  constructor() {
    super();
  }

  ngOnInit(): void {
    super.ngOnInit();
    this.items = this.item.items.map((dItem) => this.mapDropdownItem(dItem));
  }

  private mapDropdownItem(item: IDropdownItem): IDropdownItem {
    const newItem: IDropdownItem = {
      ...item,
      id: item.id, 
      label: item.label,
      icon: item.icon,
      disabled: item.disabled,
      url: item.url,
      urlExternal: item.urlExternal,
      urlExternalTarget: item.urlExternalTarget,
      command: item.command,
      iconLabel: item.iconLabel ,
    };

    if (newItem.children && newItem.children.length > 0) {
      newItem.children = newItem.children.map((child) =>
        this.mapDropdownItem(child),
      );
    }

    return newItem;
  }
}

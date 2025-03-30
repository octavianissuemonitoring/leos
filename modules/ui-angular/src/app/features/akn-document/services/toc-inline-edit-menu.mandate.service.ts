import { Injectable } from '@angular/core';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { Store } from '@ngrx/store';
import { TranslateService } from '@ngx-translate/core';

import {
  ARTICLE_TYPE_CHANGE_ACTION_ID,
  ARTICLE_TYPE_DEFINITION,
  ARTICLE_TYPE_REGULAR,
  CROSSHEADING_CHANGE_TYPE_ACTION_ID,
  CROSSHEADING_CHANGE_TYPE_BULLET_NUM_ID,
  CROSSHEADING_CHANGE_TYPE_INDENT_ID,
  CROSSHEADING_CHANGE_TYPE_NO_GRAPHIC_ID,
  DIVISION_CHANGE_TYPE_1_ID,
  DIVISION_CHANGE_TYPE_2_ID,
  DIVISION_CHANGE_TYPE_3_ID,
  DIVISION_CHANGE_TYPE_4_ID,
  DIVISION_CHANGE_TYPE_ACTION_ID,
  INDENT_CHANGE_TYPE_ACTION_ID,
  INDENT_CHANGE_TYPE_LONG_INDENT_ID,
  INDENT_CHANGE_TYPE_NO_GRAPHIC_ID,
  INDENT_CHANGE_TYPE_NUMBERED_ID,
  POINT_CHANGE_TYPE_ACTION_ID,
  POINT_CHANGE_TYPE_LONG_INDENT_ID,
  POINT_CHANGE_TYPE_NO_GRAPHIC_ID,
  POINT_CHANGE_TYPE_NUMBERED_ID,
} from '@/features/akn-document/constants/inline-toc-actions.constants';
import { TableOfContentService } from '@/features/akn-document/services/table-of-content.service';
import { TableOfContentEditService } from '@/features/akn-document/services/table-of-content-edit.service';
import { ValidateTocService } from '@/features/akn-document/services/validate-node-drop.service';
import { DocumentConfig, NumberingConfig, NumberingType } from '@/shared';
import {
  ARTICLE,
  BLOCK,
  CROSSHEADING,
  DIVISION,
  HASH_NUM_VALUE,
  INDENT,
  LIST,
  POINT,
} from '@/shared/constants';
import { TableOfContentItemVO, TocItem } from '@/shared/models/toc.model';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { DocumentService } from '@/shared/services/document.service';
import {
  findNodeById,
  getItemIndentLevel,
  getNumberingConfig,
  getNumberingTypeByLanguage,
  getTocItemByNumberingType,
  updateDepthOfTocItems,
} from '@/shared/utils/toc.utils';

import { TocInlineEditMenuService } from './toc-inline-edit-menu.service';
import { EuiDropdownComponent } from '@eui/components/eui-dropdown';
import { DropdownModel } from '@/shared/dropdown.model';

@Injectable()
export class TocInlineEditMenuMandateService extends TocInlineEditMenuService {

  private active_point_style = '';
  private active_paragraph_style = '';

  constructor(
    protected store: Store<any>,
    protected dialogService: EuiDialogService,
    protected tocEditService: TableOfContentEditService,
    protected coEditionService: CoEditionServiceWS,
    protected translateService: TranslateService,
    protected tocService: TableOfContentService,
    protected documentService: DocumentService,
    protected validateNodeService: ValidateTocService,
  ) {
    super(
      store,
      dialogService,
      validateNodeService,
      tocEditService,
      coEditionService,
      translateService,
      tocService,
      documentService,
    );
  }

  protected buildTypeSpecificItems(
    node: TableOfContentItemVO,
  ): DropdownModel[] {
    const items: DropdownModel[] = [];
    switch (node.tocItem.aknTag) {
      case CROSSHEADING:
        items.push(this.buildCrossHeadingItem(node));
        break;
      case BLOCK:
        break;
      case DIVISION:
        items.push(this.buildDivisionItem(node));
        break;
      case POINT:
        items.push(this.buildPointItem(node));
        break;
      case INDENT:
        items.push(this.buildIndentItem(node));
        break;
      case ARTICLE:
        // items.push(this.buildArticleItem(node));
        break;
    }
    return items;
  }

  private buildPointItem(node: TableOfContentItemVO): DropdownModel {
    return {
      id: POINT_CHANGE_TYPE_ACTION_ID,
      label: this.translateService.instant(
        'toc.edit.window.item.list.type.change',
      ),
      children: [
        {
          id: POINT_CHANGE_TYPE_NO_GRAPHIC_ID,
          label: this.translateService.instant('toc.item.type.bullet'),
          command: () =>
            this.handleIndentListRadioButtonGroupChange('BULLET_NUM'),
        },
        {
          id: POINT_CHANGE_TYPE_LONG_INDENT_ID,
          label: this.translateService.instant('toc.item.type.indent'),
          command: () => this.handleIndentListRadioButtonGroupChange('INDENT'),
        },
        {
          id: POINT_CHANGE_TYPE_NUMBERED_ID,
          label: this.translateService.instant(
            'toc.edit.window.item.list.type.numbered',
          ),
          command: () =>
            this.handleIndentListRadioButtonGroupChange('POINT_NUM'),
        },
      ],
    };
  }

  private buildIndentItem(node: TableOfContentItemVO): DropdownModel {
    return {
      id: INDENT_CHANGE_TYPE_ACTION_ID,
      label: this.translateService.instant(
        'toc.edit.window.item.list.type.change',
      ),
      children: [
        {
          id: INDENT_CHANGE_TYPE_NO_GRAPHIC_ID,
          label: this.translateService.instant('toc.item.type.bullet'),
          command: () =>
            this.handleIndentListRadioButtonGroupChange('BULLET_NUM'),
        },
        {
          id: INDENT_CHANGE_TYPE_LONG_INDENT_ID,
          label: this.translateService.instant('toc.item.type.indent'),
          command: () => this.handleIndentListRadioButtonGroupChange('INDENT'),
        },
        {
          id: INDENT_CHANGE_TYPE_NUMBERED_ID,
          label: this.translateService.instant(
            'toc.edit.window.item.list.type.numbered',
          ),
          command: () =>
            this.handleIndentListRadioButtonGroupChange('POINT_NUM'),
        },
      ],
    };
  }

  private handleIndentListRadioButtonGroupChange(value) {
    const selectedNode = this.getTargetNode();
    const tocItems = this.tocService.getCurrentTocItems();
    const toc = this.tocService.getCurrentToc();
    const oldValue = getNumberingTypeByLanguage(
      selectedNode.tocItem,
      this.documentConfig.langGroup,
    );
    this.active_point_style = value;

    //save snapshot of old tree
    this.tocEditService.handleNodeChanges(toc, true);
    const newTocItem = getTocItemByNumberingType(
      tocItems,
      value,
      INDENT,
      this.documentConfig.langGroup,
    );
    const parentNode = findNodeById(toc, selectedNode.parentItem);
    this.propagateListType(
      toc,
      this.findRootList(toc, selectedNode),
      newTocItem,
    );
    this.tocEditService.handleNodeChanges(toc);
  }

  private propagateListType(
    root: TableOfContentItemVO[],
    list: TableOfContentItemVO[],
    newTocItem: TocItem,
  ) {
    const newNumberingValue = this.getNewNumberingFromListTocItem(
      list,
      newTocItem,
      this.documentConfig.numberingConfig,
    );
    for (const n of list) {
      if (n.tocItem.aknTag === POINT || n.tocItem.aknTag === INDENT) {
        n.tocItem = newTocItem;
        n.number = newNumberingValue;

        this.propagateListType(root, this.findChildLists(n), newTocItem);
      }
    }
  }

  private getNewNumberingFromListTocItem(
    list: TableOfContentItemVO[],
    tocItem: TocItem,
    numberingConfigs: NumberingConfig[],
  ) {
    const toc = this.tocService.getCurrentToc();
    let sequence = '#';
    const numType = getNumberingTypeByLanguage(
      tocItem,
      this.documentConfig.langGroup,
    );
    const config = getNumberingConfig(numberingConfigs, numType);
    if (list && list.length > 0 && config && !config.numbered) {
      const firstChild = list.at(0);
      if (config && (!config.levels || config.levels.levels.length === 0)) {
        sequence = config.prefix + config.sequence + config.suffix;
      } else if (config && config.levels && config.levels.levels.length > 0) {
        const level = 0;
        getItemIndentLevel(
          toc,
          findNodeById(toc, firstChild.parentItem),
          level,
          [POINT, INDENT],
        );
        if (level >= 0 && level < config.levels.levels.length) {
          const numberingLevel = config.levels.levels.at(level);
          const numberingConfigLevel = getNumberingConfig(
            numberingConfigs,
            numberingLevel.numberingType,
          );
          if (numberingConfigLevel)
            sequence =
              numberingConfigLevel.prefix +
              numberingConfigLevel.sequence +
              numberingConfigLevel.suffix;
        }
      }
    }
    return sequence;
  }

  private findChildLists(item: TableOfContentItemVO) {
    let childLists: TableOfContentItemVO[] = [];
    const childItems = item.childItems.filter((n) =>
      [POINT, INDENT].includes(n.tocItem.aknTag),
    );
    if (childItems && childItems.length > 0) {
      childLists = [...childItems];
    } else {
      for (const child of item.childItems) {
        if (child.tocItem.aknTag === LIST) {
          const filtered = item.childItems.filter((n) =>
            [POINT, INDENT].includes(n.tocItem.aknTag),
          );
          filtered.forEach((n) => childLists.push(n));
        }
      }
    }
    return childLists;
  }

  private findRootList(
    root: TableOfContentItemVO[],
    item: TableOfContentItemVO,
  ) {
    let tmpItem = item;
    let parentItem = findNodeById(root, item.parentItem);
    while (
      parentItem &&
      (parentItem.tocItem.aknTag === LIST ||
        parentItem.tocItem.aknTag === POINT ||
        parentItem.tocItem.aknTag === INDENT)
    ) {
      tmpItem = parentItem;
      parentItem = findNodeById(root, parentItem.parentItem);
    }
    if (tmpItem.tocItem.aknTag !== LIST)
      tmpItem = findNodeById(root, tmpItem.parentItem);
    return tmpItem.childItems.filter((n) =>
      [POINT, INDENT].includes(n.tocItem.aknTag),
    );
  }

}

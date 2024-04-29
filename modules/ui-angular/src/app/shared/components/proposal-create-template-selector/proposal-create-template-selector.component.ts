import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
} from '@angular/core';
import { Subject, takeUntil } from 'rxjs';
import { appConfig } from 'src/config';

import { CatalogItem } from '@/shared';
import { ProposalService } from '@/shared/services/proposal.service';
import { EuiTreeComponent } from '@eui/components/eui-tree';
import { EuiMenuItem } from '@eui/components/eui-menu';

const defaultLanguage =
  appConfig.global.i18n.i18nService.defaultLanguage.toUpperCase();
const iconClassCategory = 'folder:sharp';
const iconClassTemplate = 'document:sharp';

@Component({
  selector: 'app-proposal-create-template-selector',
  templateUrl: './proposal-create-template-selector.component.html',
  styleUrls: ['./proposal-create-template-selector.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProposalCreateTemplateSelectorComponent
  implements OnInit, OnDestroy
{
  @Input() translationKey: 'document' | 'draft' = 'document';
  @Output() navigationClick = new EventEmitter<void>();
  @Output() selectTemplate = new EventEmitter<CatalogItem | null>();
  @Output() selectLanguage = new EventEmitter<string>();
  @ViewChild('treeComponent') treeComponent: EuiTreeComponent;
  event: Event;
  filterText: string;
  isExpanded: boolean;
  treeNodes: EuiMenuItem [] = [];
  selectedLanguage: string;
  languages: Array<{ code: string; label: string }>;
  doubleClickTimer: any;
  filteredNodes: EuiMenuItem [] = [];

  private destroy$ = new Subject<void>();
  private templates: Map<string, CatalogItem> = new Map();

  constructor(
    private cd: ChangeDetectorRef,
    private proposalService: ProposalService,
  ) {
    this.setInitialState();
  }

  ngOnInit() {
    this.proposalService.templateCatalog$
      .pipe(takeUntil(this.destroy$))
      .subscribe((catalog) => {
        this.loadTemplates(catalog);
        this.cd.detectChanges(); // trigger `treeComponent` update
      });
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.unsubscribe();
  }

  reset() {
    this.isExpanded = true;
    this.selectedLanguage = '';
    this.languages = [];
    this.treeComponent.expandAll();
    //this.treeComponent.resetSelection();
    this.cd.detectChanges();
  }

  onDocumentTypeFilter(documentType: string) {
    this.filteredNodes = this.filterNodesByDocumentType(
      this.treeNodes,
      documentType,
    );
  }

  onLanguageChanged(langCode: string) {
    this.selectedLanguage = langCode;
    this.selectLanguage.emit(this.selectedLanguage);
  }

  toggleExpanded(expand = !this.isExpanded) {
    this.isExpanded = expand;
    if (this.isExpanded) {
      this.treeComponent.expandAll();
    } else {
      this.treeComponent.collapseAll();
    }
  }

  simulateDoubleClick(node: EuiMenuItem ): void {
    const delay = 300; // Adjust the delay (in milliseconds) as needed

    if (this.doubleClickTimer) {
      clearTimeout(this.doubleClickTimer);
      this.doubleClickTimer = null;
      this.onNodeClick(node, true); // Handle the double click
    } else {
      this.doubleClickTimer = setTimeout(() => {
        this.doubleClickTimer = null;
        this.onNodeClick(node); // Handle the single click
      }, delay);
    }
  }

  onNodeClick(node: EuiMenuItem , isDoubleClicked = false) {
    if (this.templates.has(node.id)) {
      this.setTemplate(this.templates.get(node.id));
      if (isDoubleClicked) {
        this.navigationClick.emit();
      }
    } else {
      this.unsetTemplate();
    }
  }

  private loadTemplates(catalogItems: CatalogItem[] | null) {
    catalogItems ??= [];
    this.templates = this.extractTemplatesFromCatalog(catalogItems);
    this.treeNodes = this.catalogToTreeNodes(catalogItems);
    this.filteredNodes = JSON.parse(JSON.stringify(this.treeNodes));
  }

  private extractTemplatesFromCatalog(catalogItems: CatalogItem[]) {
    const getChildTemplates = (item: CatalogItem): CatalogItem[] =>
      item.type === 'CATEGORY' ? item.items.flatMap(getChildTemplates) : [item];
    const templates = catalogItems.flatMap(getChildTemplates);
    return templates.reduce(
      (map, item) => map.set(item.id, item),
      new Map<string, CatalogItem>(),
    );
  }

  private catalogToTreeNodes(catalogItems: CatalogItem[]) {
    catalogItems = catalogItems.filter((c) => !c.hidden);
    return catalogItems.map((item) => this.catalogItemToEuiMenuItem (item));
  }

  private catalogItemToEuiMenuItem (item: CatalogItem): EuiMenuItem  {
    const { id, names, type, enabled, items, hidden } = item;
    const label = this.proposalService.getTranslation(names);
    const iconClass =
      type === 'CATEGORY' ? iconClassCategory : iconClassTemplate;
    const disabled = !enabled;
    const children =
      type === 'CATEGORY' && !hidden && enabled
        ? items
            .filter((child) => !child.hidden)
            .map((child) => this.catalogItemToEuiMenuItem (child))
        : [];
    const isEmptyCategory = type === 'CATEGORY' && !children.length;
    const isTemplate = type !== 'CATEGORY';
    return new EuiMenuItem ({
      id,
      label,
      iconClass,
      disabled,
      expanded: this.isExpanded,
      children,
      ...(isEmptyCategory
        ? {
            // add a dummy child to force the toggle button to be displayed
            // then hide it using css, while keeping the indentation
            children: [new EuiMenuItem ({ disabled: true, visible: false })],
            tooltipLabel: 'empty-category',
          }
        : {}),
      ...(isTemplate
        ? {
            // add a dummy child to force the toggle button to be displayed
            // then hide it using css, while keeping the indentation
            children: [new EuiMenuItem ({ disabled: true, visible: false })],
            tooltipLabel: 'template',
          }
        : {}),
    });
  }

  private setInitialState() {
    this.filterText = '';
    this.isExpanded = true;
    this.selectedLanguage = '';
    this.languages = [];
  }

  private setTemplate(item: CatalogItem) {
    this.selectTemplate.emit(item);
    this.setLanguagesFromLangMap(item.languages);

    const codes = Object.keys(item.languages);
    const newLanguage = codes.includes(this.selectedLanguage)
      ? this.selectedLanguage
      : codes.includes(defaultLanguage)
      ? defaultLanguage
      : codes[0];
    if (this.selectedLanguage !== newLanguage) {
      this.onSelectLanguage(newLanguage);
    }
  }

  private unsetTemplate() {
    this.languages = [];
    this.onSelectLanguage('');
  }

  private setLanguagesFromLangMap(languages: Record<string, string>) {
    this.languages = Object.keys(languages).map((code) => ({
      code,
      label: languages[code],
    }));
  }

  private onSelectLanguage(code: string) {
    this.selectedLanguage = code;
    this.selectLanguage.emit(code);
  }

  private filterNodesByDocumentType(
    nodes: EuiMenuItem [] | undefined,
    documentType: string,
  ): EuiMenuItem [] {
    if (!nodes) {
      return [];
    }

    const documentTypeLower = documentType.toLowerCase();

    return nodes.reduce((acc: EuiMenuItem [], node: EuiMenuItem ) => {
      const label = node.label?.toLowerCase();

      if (label && label.includes(documentTypeLower)) {
        return [...acc, node];
      }

      const filteredChildren = this.filterNodesByDocumentType(
        node.children,
        documentType,
      );
      if (filteredChildren.length > 0) {
        const newNode: EuiMenuItem  = {
          ...node,
          children: filteredChildren,
          //hasChildren: true,
        };
        return [...acc, newNode];
      }
      return acc;
    }, []);
  }
}

import { CdkDragDrop, CdkDragMove } from '@angular/cdk/drag-drop';
import { NestedTreeControl } from '@angular/cdk/tree';
import { DOCUMENT } from '@angular/common';
import {
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  Inject,
  Input,
  NgZone,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
} from '@angular/core';
import { MatTreeNestedDataSource } from '@angular/material/tree';
import { EuiDialogService } from '@eui/components/eui-dialog';
import { TranslateService } from '@ngx-translate/core';
import { cloneDeep, keys } from 'lodash-es';
import {
  BehaviorSubject,
  combineLatest,
  debounceTime,
  distinctUntilChanged,
  filter,
  Observable,
  Subject,
  take,
  takeUntil,
} from 'rxjs';

import { TocInlineEditMenuService } from '@/features/akn-document/services/toc-inline-edit-menu.service';
import { ConfirmDeleteDialogComponent } from '@/shared/components/confirm-delete-dialog/confirm-delete-dialog.component';
import {
  ADD,
  BULLET_NUM,
  CN,
  CONTENT_SEPARATOR,
  DELETE,
  HASH_NUM_VALUE,
  LEOS_TC_DELETE_ACTION,
  LEOS_TC_INSERT_ACTION,
  LEOS_TC_MOVE_ACTION,
  LEOS_TC_MOVE_TO_ORIGIN_ACTION,
  MAX_TRUNCATION_LIMIT,
  MOVE_FROM,
  MOVE_LABEL_SPAN_START_TAG,
  MOVE_TO,
  MOVED_TITLE_SPAN_START_TAG,
  NUM_HEADING_SEPARATOR,
  ONE_LINE_NODE_LABEL_LENGTH,
  PARAGRAPH,
  RESTORED,
  SPACE,
  SPAN_END_TAG,
  TBLOCK,
  TIME_TO_CLEAR_INVALID,
} from '@/shared/constants/toc.constant';
import { DocumentConfig } from '@/shared/models';
import { DragAction } from '@/shared/models/drag-action.model';
import { NodeValidation } from '@/shared/models/drop-response.model';
import { TableOfContentItemVO, TocItem } from '@/shared/models/toc.model';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { DocumentService } from '@/shared/services/document.service';
import { scrollInParent } from '@/shared/utils';
import { capitalizeFirstLetter } from '@/shared/utils/string.utils';
import {
  checkPositionAfterValidation,
  checkPositionAfterValidationExplanatory,
  findNodeById, findNodeSiblingById,
  getItemSoftStyle,
  getNumberingTypeByLanguage, getTocItemByAknTag,
  isFirstPointOrSubparagraph,
  removeTag, toCamelCaseEnum,
} from '@/shared/utils/toc.utils';

import { TableOfContentService } from '../../services/table-of-content.service';
import { TableOfContentEditService } from '../../services/table-of-content-edit.service';
import { ValidateTocService } from '../../services/validate-node-drop.service';

@Component({
  selector: 'app-document-toc',
  templateUrl: './document-toc.component.html',
  styleUrls: ['./document-toc.component.scss'],
})
export class DocumentTocComponent
  implements OnInit, OnDestroy, AfterViewInit
{
  @Input() documentType: string;
  @Input() documentRef: string;
  @Input() versionId: string;
  @Input() readonly = true;
  @Output() reBuildTocItems: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('treeContainer') treeContainer: ElementRef<HTMLElement>;
  @ViewChild('tree', { read: ElementRef }) treeElRef: ElementRef<HTMLElement>;
  documentConfig: DocumentConfig;

  @Input() isEditMode = false;
  lastSelectedNode: TableOfContentItemVO = null;
  selectedNodes: Set<TableOfContentItemVO> = new Set([]);
  parentSelectedNode: TableOfContentItemVO = null;
  prevSelectedNode: TableOfContentItemVO = null;
  nextSelectedNode: TableOfContentItemVO = null;
  selectedNodeToMove: TableOfContentItemVO = null;
  isToCDraft: boolean;
  messageFromValidation: string;
  warningMessagesFromSelection: string;
  warningMessagesFromValidation: string[];
  isDropValid: boolean;
  isTreeValidationWarning: boolean;
  isSelectionWarning: boolean;
  showWarningIcon: boolean;
  refreshWarningIcon: boolean;
  dragAction: DragAction;
  expandedNodeIds = new Set<string>();
  invalidNodes: Set<TableOfContentItemVO>;

  //related to drag and drop ui actions
  prevElem: HTMLElement;
  prevAction: string;
  dragTimer: any;

  //environment var
  environment = process.env.NG_APP_LEOS_INSTANCE;

  treeControl: NestedTreeControl<TableOfContentItemVO>;
  dataSource: MatTreeNestedDataSource<TableOfContentItemVO>;

  draggedItems: TableOfContentItemVO[] = [];
  targetNode: TableOfContentItemVO = null;
  isVisible = true;
  @ViewChild('deleteTocConfirmation')
  deleteDialog: ConfirmDeleteDialogComponent;
  private tooltips = new Map<TableOfContentItemVO, string>();
  private tooltipTimers = new Set<number>();
  private resizeObserver: ResizeObserver;
  private cancelPendingPersistTreeHeight: () => void;
  private destroy$: Subject<any> = new Subject();
  private zoneOnStable$: Observable<any>;

  private seeTrackChanges = false;
  private trackChangesEnabled = false;

  constructor(
    private documentService: DocumentService,
    private dialogService: EuiDialogService,
    public translateService: TranslateService,
    private coEditionService: CoEditionServiceWS,
    private validateTocService: ValidateTocService,
    private tocEditService: TableOfContentEditService,
    private tocService: TableOfContentService,
    private tocInlineEditMenuService: TocInlineEditMenuService,
    @Inject(DOCUMENT) private document: Document,
    private zone: NgZone,
    private cdr: ChangeDetectorRef,
  ) {
    this.zoneOnStable$ = this.zone.onStable.pipe(
      takeUntil(this.destroy$),
      debounceTime(100),
      take(1),
    );
    this.treeControl = new NestedTreeControl<TableOfContentItemVO>(
      this.getChildren,
    );
    this.dataSource = new MatTreeNestedDataSource();
    this.documentService.documentConfig$
      .pipe(takeUntil(this.destroy$))
      .subscribe((dConfig) => {
        this.documentConfig = dConfig;
      });
    this.tocService.selectedNode$
      .pipe(takeUntil(this.destroy$))
      .subscribe((selectedNode) => {
        this.lastSelectedNode = selectedNode;
      });
    this.tocService.isTocDraft$
      .pipe(takeUntil(this.destroy$))
      .subscribe((isDraft) => {
        this.isToCDraft = isDraft;
      });
  }

  ngOnDestroy(): void {
    this.resizeObserver.disconnect();
    this.clearNodeTooltips();
    this.destroy$.next(null);
    this.destroy$.complete();
  }

  ngOnInit() {
    combineLatest([this.tocService.toc$, this.documentService.documentConfig$])
      .pipe(
        takeUntil(this.destroy$),
        filter(([_, dConfig]) => !!dConfig),
      )
      .subscribe(([toc, config]) => {
        //expand the default nodes if the expanded state is empty

          this.setByDefaultExpandedNodes(toc);

        this.expandNodesFromHistory(toc);
        this.setTree(toc);
      });

    this.validateTocService.dropValidationResult$
      .pipe(takeUntil(this.destroy$), filter(Boolean))
      .subscribe((result) => {
        this.handleNodeValidationResult(result);
      });

    this.tocService.tocValidation$
      .pipe(takeUntil(this.destroy$), filter(Boolean))
      .subscribe((result) => {
        this.handleNodeValidationResult(result);
      });

    this.documentService.trackChangesStatus$.subscribe((status) => {
      this.seeTrackChanges =
        this.documentService.isCNInstance() || status.isTrackChangesShowed;
      this.trackChangesEnabled = status.isTrackChangesEnabled;
    });
  }

  ngAfterViewInit() {
    this.setupResizeObserver();
    this.coEditionService.getDocCoEditionInfo()
      .pipe(takeUntil(this.destroy$))
      .subscribe((c) => {
        this.rerender();
      });
    this.documentService.refreshView$
      .pipe(takeUntil(this.destroy$))
      .subscribe((documentView) => {
        if (documentView) {
          this.tocService.reloadToc();
        }
      });
  }
  seeTocItemStyling() {
    return this.seeTrackChanges;
  }

  shouldBeVisible(node: TableOfContentItemVO): boolean {
    if (!this.seeTrackChanges) {
      return (
        !node.trackChangeAction ||
        node.trackChangeAction !== LEOS_TC_DELETE_ACTION
      );
    }
    return true;
  }

  getNodeTooltip(node: TableOfContentItemVO): string {
    if (!this.tooltips.has(node)) {
      this.tooltips.set(node, ''); // to avoid multiple requests for the same node
      this.updateNodeTooltip(node);
    }
    return this.tooltips.get(node) ?? '';
  }

  isLabelTextMoreThanOneLine(label: string) {
    return label.length >= ONE_LINE_NODE_LABEL_LENGTH;
  }

  getNodeStyling(node: TableOfContentItemVO): string {
    if (this.seeTocItemStyling()) {
      return node.tocStyling;
    }
  }

  getNodeLabel(label: string) {
    if (!this.seeTocItemStyling()) {
      return label.replace(
        /<span class="leos-soft-move-label">.*?<\/span>/gi,
        '',
      );
    }
    return label;
  }

  getChildren = (node: TableOfContentItemVO) => node.childItems;

  hasChildren = (index: number, node: TableOfContentItemVO) =>
    node.childItems.length > 0;

  blockMoveOrDelete = (node: TableOfContentItemVO) => {
    if (node.parentItem) {
      const parentNode = findNodeById(
        this.treeControl.dataNodes,
        node.parentItem
      );
      return parentNode.tocItem.allowDeleteAllChildren === false
        && parentNode.childItems.filter(elem => elem.tocItem.aknTag == parentNode.tocItem.countableChildren).filter(elem => elem.trackChangeAction !== 'delete').length === 1;
    }
    return false;
  }

  shouldAddMoveLabel(tocItem: TableOfContentItemVO) {
    return (
      tocItem.softActionRoot &&
      (MOVE_TO === tocItem.softActionAttr ||
        MOVE_FROM === tocItem.softActionAttr)
    );
  }

  getLabel(node: TableOfContentItemVO) {
    if (node != null) {
      if (
        getNumberingTypeByLanguage(
          this.tocService.getCurrentTocItems(),
          node.tagName,
          this.documentConfig?.langGroup,
        ) === BULLET_NUM
      ) {
        return this.translateService.instant('toc.item.type.bullet');
      } else if (node.blockSignature) {
        return this.translateService.instant(
          'toc.item.type.signatory',
        );
      } else {
        return this.translateService.instant(
          'toc.item.type.' + toCamelCaseEnum(node.tagName).toLowerCase(),
        );
      }
    }
  }

  handleNodeChanges(event) {
    if (event.saveSnapshot) {
      this.tocEditService.setTreeHistory(event.newTree);
      return;
    }
    this.tocService.setTocIsDraft(true);
    this.highlightInvalidNodes();
    this.tocEditService.setTree(event.newTree);
  }

  isNodeSelected() {
    return this.selectedNodes.size > 0;
  }

  expandAll() {
    this.treeControl.expandAll();
  }

  colllapseAll() {
    this.treeControl.collapseAll();
  }

  handleInvalidNodes(event: Set<TableOfContentItemVO>) {
    this.invalidNodes = event;
    //show invalid message
    if (event.size > 0) {
      this.messageFromValidation = this.translateService.instant(
        'page.editor.toc.invalid-node.save-error',
      );
      setTimeout(() => {
        this.clearValidationMessage();
      }, TIME_TO_CLEAR_INVALID);
      //clear any invalid node that was removed
      setTimeout(() => {
        //TODO:
        this.highlightInvalidNodes();
      });
    } else {
      this.clearValidationMessage();
    }
  }

  highlightInvalidNodes() {
    this.document
      .querySelectorAll('.invalid-node')
      .forEach((el) => el.classList.remove('invalid-node'));
    for (const node of this.invalidNodes || []) {
      //hilight invalid nodes
      const element = document.querySelector(`[data-id=${node.id}]`);
      if (element){
        if(element.children[1].children[0].tagName === 'APP-CO-EDITION-INFO'){
          element.children[1].children[1].classList.add('invalid-node');
        }else{
          element.children[1].children[0].classList.add('invalid-node');
        }
      }
    }
  }

  get selectedNodesArray() {
    return Array.from(this.selectedNodes);
  }

  clearHighlightInvalidNodes() {
    this.document
      .querySelectorAll('.invalid-node')
      .forEach((el) => el.classList.remove('invalid-node'));
  }

  getDraggedNodes(node: TableOfContentItemVO): TableOfContentItemVO[] {
    return this.isSelected(node) ? Array.from(this.selectedNodes.values()) : [node];
  }

  isSelected(node: TableOfContentItemVO) {
    for (var selectedNode of this.selectedNodes.values()) {
      if (selectedNode.id == node.id) {
        return true;
      }
    }
    return false;
  }

  handleNodeSelect(node: TableOfContentItemVO, $event, scrollTo = true) {
    $event?.stopImmediatePropagation();
    const lastSelectedType = this.lastSelectedNode ? this.lastSelectedNode.tagName : null;

    if ($event && $event.ctrlKey) {
      if (lastSelectedType == null || lastSelectedType == node.tagName) {
        if (this.isSelected(node)) {
          this.selectedNodes.delete(node);
        } else {
          this.selectedNodes.add(node);
        }
        this.lastSelectedNode = node;
      } else if (lastSelectedType != null) {
        this.isSelectionWarning = true;
        this.warningMessagesFromSelection = this.translateService.instant("toc.edit.select.same.type");
        setTimeout(() => {
          this.isSelectionWarning = false;
        }, 5000);
      }
    } else if ($event) {
      this.selectedNodes = new Set([]);
      this.selectedNodes.add(node);
      this.lastSelectedNode = node;
    } else {
      this.lastSelectedNode = node;
    }

    this.parentSelectedNode = findNodeById(this.treeControl.dataNodes, this.lastSelectedNode.parentItem);
    this.prevSelectedNode = findNodeSiblingById(this.treeControl.dataNodes, this.lastSelectedNode, true);
    this.nextSelectedNode = findNodeSiblingById(this.treeControl.dataNodes, this.lastSelectedNode, false);

    if (!scrollTo) return;

    this.scrollNodeIntoView(node);
    this.scrollToDocumentElement(node, 'docContainer');
    const syncScrollElements =
      document.querySelectorAll(`.sync-scroll-enabled`);
    syncScrollElements.forEach((element) => {
      if (element.id !== 'docContainer') {
        this.scrollToDocumentElement(node, element.id);
      }
    });
  }

  cancelDrop() {
    this.restoreExpanded(this.treeControl.dataNodes);
    this.clearDragInfo();
  }

  //a node can be dropped from two sources
  //1) the ToC itself
  //2) the drag elements found on the left
  onDrop(event: CdkDragDrop<TableOfContentItemVO[]>) {
    if (this.dragAction.targetId === null) {
      this.cancelDrop();
      return;
    }

    const nodeTarget = findNodeById(
      this.treeControl.dataNodes,
      this.dragAction.targetId,
    );

    const targetTocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), nodeTarget.tagName);

    const nodesDragged = event.item.data instanceof Array ? event.item.data : [event.item.data];
    let nodesDraggedOrdered = this.reorderIdsByTreeTraversal(this.treeControl.dataNodes, nodesDragged);

    //In case we are dragging a new element
    if (nodesDraggedOrdered.length !== nodesDragged.length){
      nodesDraggedOrdered = nodesDragged;
    }
    if (nodesDraggedOrdered.length > 1 && this.dragAction.action !== 'BEFORE' && nodesDraggedOrdered[0].tagName === nodeTarget.tagName)
    {
      nodesDraggedOrdered = nodesDraggedOrdered.slice().reverse();
    }

    if (this.dragAction.isAdd) {
      for (let nodeDragged of nodesDraggedOrdered) {
        nodeDragged.newNode = true;
      }
    }

    //TODO : Fix this => this is a hack for allowing the root to go for validation otherwise it will fail to find the nodeParent and will not send it for validaiton
    if (targetTocItem.root) {
      nodeTarget.parentItem = nodeTarget.id;
    }

    const parentNode = findNodeById(
      this.treeControl.dataNodes,
      nodeTarget.parentItem,
    );

    // validate Drop
    this.validateAndMove(
      nodesDraggedOrdered,
      nodeTarget,
      parentNode,
      this.dragAction.action,
      this.dragAction.isAdd,
    );
  }

  reorderIdsByTreeTraversal(rootNodes: TableOfContentItemVO[], unorderedNodes: TableOfContentItemVO[]): TableOfContentItemVO[] {
    const targetIds = new Set(unorderedNodes.map(n => n.id));
    const ordered: TableOfContentItemVO[] = [];
    let found = 0;
    const total = targetIds.size;

    function depthFirstSearch(node: TableOfContentItemVO): boolean {

      if (targetIds.has(node.id)) {
        const match = unorderedNodes.find(n => n.id === node.id);

        if (match) {
          ordered.push(match);
        }

        found++;

        if (found === total) {
          return true;
        }
      }

      for (const child of node.childItems || []) {
        if (depthFirstSearch(child)) {
          return true;
        }
      }

      return false;
    }

    for (const root of rootNodes) {
      if (depthFirstSearch(root)) {
        break;
      }
    }

    return ordered;
  }


  dragMoved(event: CdkDragMove<TableOfContentItemVO[]>, isAdd: boolean = false) {
    //introduce a small debounce , when the toc gets to large we have performance issues
    //drag moved runs on every drag and drop move , this means a lot ...
    let draggedNodes : TableOfContentItemVO[];
    clearTimeout(this.dragTimer);
    this.dragTimer = setTimeout(() => {
      this.clearDragInfo();

      let el = this.document.elementFromPoint(
        event.pointerPosition.x,
        event.pointerPosition.y,
      );
      const node = this.getToMatNodeFromChild(el);
      if (node) {
        draggedNodes = Array.from(this.selectedNodes.values());
        const targetId = node.getAttribute('data-id');
        const level = parseInt(node.getAttribute('aria-level'), 10);

        if (!node || !level) {
          this.dragAction = null;
          return;
        }
        if(node.children[1].children[0].tagName === 'APP-CO-EDITION-INFO'){
          el = node.children[1].children[1];
        }else{
          el = node.children[1].children[0];
        }

        const targetRect = el.getBoundingClientRect();
        const oneThird = targetRect.height / 3;
        if (event.pointerPosition.y - targetRect.top < oneThird) {
          this.dragAction = {
            action: 'BEFORE',
            targetId,
            level,
            isAdd,
          };
        } else if (event.pointerPosition.y - targetRect.top > 2 * oneThird) {
          this.dragAction = {
            action: 'AFTER',
            targetId,
            level,
            isAdd,
          };
        } else {
          this.dragAction = {
            action: 'AS_CHILDREN',
            targetId,
            level,
            isAdd,
          };
        }
        this.showNodeInsertion(node);
      }
    }, 5);
  }

  nodeExpanded(node: TableOfContentItemVO) {
    this.treeControl.expand(node);
    node.expanded = true;
    this.expandedNodeIds.add(node.id);
    //wait for the node to render and then show if invalid
    setTimeout(() => {
      this.highlightInvalidNodes();
    });
  }

  nodeCollapsed(node: TableOfContentItemVO) {
    this.treeControl.collapse(node);
    node.expanded = false;
    this.expandedNodeIds.delete(node.id);
  }

  setTree(toc: TableOfContentItemVO[] | null) {
    if (!Array.isArray(toc)) toc = [];
    this.persistTreeHeight(); // hack to maintain scroll position
    this.prepareTreeForDisplay(toc);
    this.checkNodesToRender(toc);
    this.dataSource.data = toc;
    this.treeControl.dataNodes = toc;
    this.clearNodeTooltips();

    this.checkForDraft();
    this.restoreExpanded(toc);

    setTimeout(() => this.rerender());

    setTimeout(() => {
      if (this.lastSelectedNode) {
        this.scrollNodeIntoView(this.lastSelectedNode);
        this.handleNodeSelect(this.lastSelectedNode, null,false);
      }
      this.highlightInvalidNodes();
    });
  }

  checkForDraft() {
    if (this.tocEditService.getTreeHistorySize() === 0) this.isToCDraft = false;
    if (this.tocEditService.getTreeHistorySize() > 0) {
      this.isToCDraft = true;
    }
  }

  resetTreeState() {
    this.clearSelectedNode();
    this.isDropValid = false;
    const initialTreeBeforeEdit = this.tocEditService.resetTreeHistory();
    if (initialTreeBeforeEdit) {
      this.tocService.setToc(initialTreeBeforeEdit);
    }
    this.tocService.setTocIsDraft(false);
    this.invalidNodes?.clear();
  }

  clearSelectedNode() {
    this.lastSelectedNode = null;
    this.selectedNodes = new Set([]);
  }

  checkNodesToRender(root: TableOfContentItemVO[]) {
    for (const n of root) {
      n.shouldRenderNode = this.shouldRenderNode(root, n);
      this.checkChildNodesToRender(root, n);
    }
  }

  isDraggable(item: TableOfContentItemVO): boolean {
    const tocItem: TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), item.tagName);
    return tocItem.draggable;
  }

  private rerender(): void {
      this.isVisible = false;
      this.cdr.detectChanges();
      this.isVisible = true;
  }

  private checkChildNodesToRender(
    root: TableOfContentItemVO[],
    parentNode: TableOfContentItemVO,
  ) {
    if (parentNode.childItems) {
      for (const child of parentNode.childItems) {
        child.shouldRenderNode = this.shouldRenderNode(root, child);
        this.checkChildNodesToRender(root, child);
      }
    }
  }

  private shouldRenderNode = (
    root: TableOfContentItemVO[],
    n: TableOfContentItemVO,
  ) => {
    const tocItem: TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), n.tagName);
    if (process.env.NG_APP_LEOS_INSTANCE === CN) {
      return (
        tocItem.display &&
        !(
          isFirstPointOrSubparagraph(root, n) &&
          !n.newNode &&
          !n.movedOnEmptyParent
        )
      );
    }
    return tocItem.display;
  };

  private scrollNodeIntoView(node: TableOfContentItemVO) {
    if (node) {
      let selectedNode = document
        .querySelector(`[data-id="${node.id}"]`);
      if (!selectedNode) {
        if (this.prevSelectedNode) {
          selectedNode = document
            .querySelector(`[data-id="${this.prevSelectedNode.id}"]`);
          this.lastSelectedNode = this.prevSelectedNode;
        } else if (this.nextSelectedNode) {
          selectedNode = document
            .querySelector(`[data-id="${this.nextSelectedNode.id}"]`);
          this.lastSelectedNode = this.nextSelectedNode;
        } else if (this.parentSelectedNode) {
          selectedNode = document
            .querySelector(`[data-id="${this.parentSelectedNode.id}"]`);
          this.lastSelectedNode = this.parentSelectedNode;
        }
      }
      selectedNode?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  }

  private populateValidationMessage(validationResult: NodeValidation) {
    this.isTreeValidationWarning = validationResult.warning;
    this.isDropValid = validationResult.success && !this.isTreeValidationWarning;
    this.getMessageFromValidation(validationResult);
  }

  private getMessageFromValidation(validationResult: NodeValidation) {
    if(this.isTreeValidationWarning) {
      this.warningMessagesFromValidation = validationResult.warningMessageKeys.map((warning) =>
        this.translateService.instant(warning)
      );
      this.showWarningIcon = true;
    } else {
      if(validationResult.sourceItem && validationResult.targetItem) {
        this.messageFromValidation = this.translateService.instant(validationResult.messageKey,
          {
            0: capitalizeFirstLetter(validationResult.sourceItem.tagName),
            1: capitalizeFirstLetter(validationResult.targetItem.tagName),
          },
        );
      }
      this.showWarningIcon = false;
    }
  }

  private clearValidationMessage() {
    this.isDropValid = null;
    //this.isTreeValidationWarning = null;
    this.messageFromValidation = null;
  }

  private getToMatNodeFromChild(el: Element) {
    if (el.classList.contains('mat-nested-tree-node')) return el;
    if (el.parentElement) {
      const parentEl = this.getToMatNodeFromChild(el.parentElement);
      if (parentEl) return parentEl;
    }
  }

  private prepareTreeForDisplay(root: TableOfContentItemVO[]) {
    for (const n of root || []) {
      if (n) {
        const tocItem: TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), n.tagName);
        if (n.soleNumbered) {
          n.tocStyling = getItemSoftStyle(n);
          let soloNumElementLabel = '';
          if (n.number && n.heading) {
            soloNumElementLabel = n.number + NUM_HEADING_SEPARATOR + n.heading;
          } else if (n.number) {
            soloNumElementLabel = n.number + SPACE;
          }
          if (tocItem.contentDisplayed) {
            soloNumElementLabel +=  soloNumElementLabel && soloNumElementLabel.length > 0 ? CONTENT_SEPARATOR : '';
            soloNumElementLabel += removeTag(n.content);
          }
          n.label = soloNumElementLabel;
        } else {
          n.tocStyling = getItemSoftStyle(n);
          let label: string = tocItem.itemDescription
            ? this.getLabel(n) + SPACE
            : '';

          const shoudlAddMovedLabel = this.shouldAddMoveLabel(n);
          if (shoudlAddMovedLabel) {
            label = MOVED_TITLE_SPAN_START_TAG.concat(' ', label);
            label += SPACE;
          }
          if (n.number && n.heading) {
            if (
              n.tagName.toLowerCase() === n.number.toLowerCase().trim()
            ) {
              n.number = HASH_NUM_VALUE;
            }
            label += n.number;
            if (shoudlAddMovedLabel) {
              label += SPAN_END_TAG;
              label += this.getMovedLabel();
            }
            if (n.tagName === TBLOCK || n.content === '') {
              label += CONTENT_SEPARATOR;
              label += n.heading;
            } else if (n.content !== '') {
              label += NUM_HEADING_SEPARATOR;
              label += n.heading;
            }
          } else if (n.number) {
            const softAction = n.numSoftActionAttr;
            if (softAction) {
              if (
                PARAGRAPH === n.tagName &&
                DELETE === softAction &&
                MOVE_TO !== n.softActionAttr
              ) {
                label +=
                  '<span class="leos-soft-num-removed">' + n.number + '</span>';
              } else if (
                PARAGRAPH === n.tagName &&
                ADD === softAction &&
                MOVE_TO !== n.softActionAttr
              ) {
                label +=
                  '<span class="leos-soft-num-new">' + n.number + '</span>';
              }
            } else {
              if (this.isIndented(n) && n.number !== n.indentOriginNumValue) {
                label +=
                  '<span class="leos-soft-num-new">' + n.number + '</span>';
              } else {
                label += n.number;
              }
              if (shoudlAddMovedLabel) {
                label += SPAN_END_TAG;
                label += this.getMovedLabel();
              }
            }
          } else if (n.heading) {
            label += n.heading;
            if (shoudlAddMovedLabel) {
              label += SPAN_END_TAG;
              label += this.getMovedLabel();
            }
          } else if (shoudlAddMovedLabel) {
            label += SPAN_END_TAG;
            label += this.getMovedLabel();
          }
          if (tocItem.contentDisplayed) {
            label += label.length > 0 ? CONTENT_SEPARATOR : '';
            label += removeTag(n.content);
          }
          n.label = label;
        }
      }
      if (n.childItems) this.prepareTreeForDisplay(n.childItems);
    }
  }

  private isIndented(item: TableOfContentItemVO) {
    return item.indentOriginType && item.indentOriginType !== RESTORED;
  }

  private getMovedLabel() {
    return (
      MOVE_LABEL_SPAN_START_TAG +
      this.translateService.instant('toc.edit.window.softmove.label') +
      SPAN_END_TAG
    );
  }

  private async validateAndMove(
    nodesDragged: TableOfContentItemVO[],
    nodeTarget: TableOfContentItemVO,
    parentNode: any,
    position: string,
    isAdd: boolean = false,
  ) {
    this.draggedItems = nodesDragged;
    this.targetNode = nodeTarget;

    const validateOneByOne = async () => {
      for (let i = 0; i < nodesDragged.length; i++) {
        let nodeDragged: TableOfContentItemVO = nodesDragged[i];
        await new Promise<void>((resolve) => {
          const subscription = this.validateTocService.dropValidationResult$.subscribe((res) => {
            if (res?.sourceItem?.id === nodesDragged[i].id) {
              subscription.unsubscribe();
              resolve();
            }
          });

          this.validateTocService.validateNodeDrop(
            this.treeControl.dataNodes,
            parentNode,
            nodeTarget,
            nodeDragged,
            [nodeDragged.id],
            nodeDragged.tagName,
            nodeTarget.id,
            nodeTarget.tagName,
            parentNode.id,
            parentNode.tagName,
            position,
            this.documentType,
            this.documentRef,
            isAdd
          );
        });
      }
    };

    await validateOneByOne();
  }

  private handleNodeValidationResult(result: NodeValidation) {
    this.populateValidationMessage(result);
    setTimeout(() => {
      this.clearValidationMessage();
    }, TIME_TO_CLEAR_INVALID);

    if (!result.success) {
      return;
    }

    this.handleAddNodeAfterValidation(
      result.targetItem,
      result.sourceItem,
      result.action?.isAdd,
      result.action?.position,
    );

    this.draggedItems = [];
    this.targetNode = null;
  }

  private isMovedToNode(node: TableOfContentItemVO) {
    return node?.softActionRoot && node?.softActionAttr === MOVE_TO;
  }

  private isDeletedNode(node: TableOfContentItemVO) {
    return node?.softActionRoot && node?.softActionAttr === DELETE;
  }

  private handleAddNodeAfterValidation(
    nodeTarget: TableOfContentItemVO,
    nodeDragged: TableOfContentItemVO,
    isAdd: boolean,
    position: string,
  ) {
    if (!nodeDragged) {
      return;
    }
    const draggedTocItem: TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), nodeDragged.tagName);
    if (this.isMovedToNode(nodeDragged) || this.isDeletedNode(nodeDragged) || !draggedTocItem.draggable) {
      this.populateValidationMessage({
        success: false,
        warning: false,
        sourceItem: nodeDragged,
        targetItem: nodeTarget,
        messageKey: 'toc.edit.window.drop.moved-or-deleted-cannot-move.error',
      } as NodeValidation);
      return;
    }
    if (nodeDragged.deletable === false) {
      this.populateValidationMessage({
        success: false,
        warning: false,
        sourceItem: nodeDragged,
        targetItem: nodeTarget,
        messageKey: 'toc.edit.window.drop.cannot.move.or.delete.error',
      } as NodeValidation);
      return;
    }
    if (this.blockMoveOrDelete(nodeDragged)) {
      this.populateValidationMessage({
        success: false,
        warning: false,
        sourceItem: nodeDragged,
        targetItem: nodeTarget,
        messageKey: 'toc.edit.window.drop.cannot.move.or.delete.only.child.error',
      } as NodeValidation);
      return;
    }

    // same type nodes will validate to response.success since in the validation processs , it will validates if it can drop as sibling and not as children
    if (position === 'AS_CHILDREN') {
      const validationResult: NodeValidation = {
        success: true,
        warning: false,
        targetItem: nodeTarget,
        sourceItem: nodeDragged,
        messageKey: 'toc.edit.window.drop.success.message',
        warningMessageKeys: [],
        action: null,
      };

      const parentNode = findNodeById(
        this.treeControl.dataNodes,
        nodeTarget.parentItem,
      );

      this.validateTocService.validateAddingItemAsChildOrSibling(
        validationResult,
        nodeDragged,
        nodeTarget,
        this.treeControl.dataNodes,
        parentNode,
        position,
      );

      if (!validationResult?.success) {
        this.populateValidationMessage(validationResult);
        return;
      }
    }
    // same type nodes will validate to response.success since in the validation processs , it will validates if it can drop as sibling and not as children
    // so the resutl.success will now mean that it can be dropped as a sibling
    if (position === 'AS_CHILDREN') {
      switch (this.documentType) {
        case 'council_explanatory':
          position = checkPositionAfterValidationExplanatory(
            this.tocService.getCurrentTocItems(),
            nodeTarget,
            nodeDragged,
            position,
            this.documentConfig.langGroup,
          );
          break;
        default:
          position = checkPositionAfterValidation(
            nodeTarget,
            nodeDragged,
            position,
          );
      }
    }

    try {
      this.tocEditService.setTreeHistory(this.treeControl.dataNodes);
      const newTree = cloneDeep(this.treeControl.dataNodes);
      const newEventItem = isAdd
        ? nodeDragged
        : findNodeById(newTree, nodeDragged.id);
      const newTargetItem = findNodeById(newTree, nodeTarget.id);
      this.addDefaultToNewItem(
        newTree,
        isAdd,
        newEventItem,
        newTargetItem,
        position,
      );
      if (isAdd) {
        this.reBuildTocItems.emit(true);
      }
      this.tocService.setTocIsDraft(true);
      setTimeout(() => {
        this.handleNodeSelect(nodeDragged, null);
      });
    } catch (e) {
      this.tocEditService.popTreeHistory();
      this.clearDragInfo(true);
      this.populateValidationMessage({
        success: false,
        sourceItem: nodeDragged,
        targetItem: nodeTarget,
        messageKey: 'toc.edit.window.drop.unexpected.error',
      } as NodeValidation);
      return;
    }
  }

  private showNodeInsertion(node: HTMLElement, invalid = false) {
    //if the action isn't defined or the action and element are the same as the previous move don't render anything
    if (
      !this.dragAction ||
      (this.dragAction.action !== 'AS_CHILDREN' &&
        node === this.prevElem &&
        this.dragAction.action === this.prevAction)
    ) {
      return;
    }

    //clean previous placeholders
    this.cleanPlaceholders();

    if (this.dragAction.action !== 'AS_CHILDREN') {
      switch (this.dragAction.action) {
        case 'AFTER':
          (node.children[2] as HTMLElement).style.height = '24px';
          (node.children[2] as HTMLElement).style.display = 'block';
          break;
        case 'BEFORE':
          (node.children[0] as HTMLElement).style.height = '24px';
          (node.children[0] as HTMLElement).style.display = 'block';
          break;
      }
    }
    if (this.dragAction.action === 'AS_CHILDREN') {
      // wrap the label not the tree
      const labelContainer = node.getElementsByTagName('li')[0];
      labelContainer.classList.add(
        `drop-${this.dragAction.action.toLocaleLowerCase()}`,
      );
      if (invalid) {
        labelContainer.classList.add(
          `drop-${this.dragAction.action.toLocaleLowerCase()}-invalid`,
        );
      }
      setTimeout(() => {
        this.clearInvalidDrop();
      }, TIME_TO_CLEAR_INVALID);
    }
    this.prevElem = node;
    this.prevAction = this.dragAction.action;
  }

  private clearDragInfo(dropped = false) {
    if (dropped) {
      this.dragAction = null;
    }
    this.document
      .querySelectorAll('.drop-before')
      .forEach((element) => element.classList.remove('drop-before'));
    this.document
      .querySelectorAll('.drop-after')
      .forEach((element) => element.classList.remove('drop-after'));
    this.document
      .querySelectorAll('.drop-as_children')
      .forEach((element) => element.classList.remove('drop-as_children'));
  }

  private cleanPlaceholders() {
    this.document.querySelectorAll('.drop-placeholder').forEach((element) => {
      (element as HTMLElement).style.height = '0px';
      (element as HTMLElement).style.display = 'none';
    });
  }

  private clearInvalidDrop() {
    this.cleanPlaceholders();
    this.document
      .querySelectorAll('.drop-before-invalid')
      .forEach((element) => element.classList.remove('drop-before-invalid'));
    this.document
      .querySelectorAll('.drop-after-invalid')
      .forEach((element) => element.classList.remove('drop-after-invalid'));
    this.document
      .querySelectorAll('.drop-as_children-invalid')
      .forEach((element) =>
        element.classList.remove('drop-as_children-invalid'),
      );
  }

  private scrollToDocumentElement(
    node: TableOfContentItemVO,
    containerId: string,
  ) {
    const el = document.querySelector(`#${containerId} #${node.id}`);
    if (el instanceof HTMLElement) {
      el.style.background = 'cornsilk';
      setTimeout(() => {
        el.style.background = '';
      }, 1000);

      scrollInParent(el, { topOffset: 100, behavior: 'smooth', left: null });
    }
  }

  private restoreExpanded(root: TableOfContentItemVO[]) {
    for (const node of root) {
      if (node.expanded) this.treeControl.expand(node);
      this.restoreExpanded(node.childItems);
    }
  }

  private setByDefaultExpandedNodes(toc: TableOfContentItemVO[] | null) {
    if (!Array.isArray(toc)) return;
    for (const node of toc) {
      if (node.childItems) {
        const tocItem: TocItem = getTocItemByAknTag(this.tocService.getCurrentTocItems(), node.tagName);
        if (tocItem.expandedByDefault) {
          this.expandedNodeIds.add(node.id);
        }
        this.setByDefaultExpandedNodes(node.childItems);
      }
    }
  }

  //used for restoring nodes after save
  private expandNodesFromHistory(toc: TableOfContentItemVO[] | null) {
    if (!Array.isArray(toc)) return;
    for (const node of toc) {
      node.expanded = this.expandedNodeIds.has(node.id);
      this.expandNodesFromHistory(node.childItems);
    }
  }

  private addDefaultToNewItem(
    tree: TableOfContentItemVO[],
    isAdd: boolean,
    eventItem: TableOfContentItemVO,
    targetElement: TableOfContentItemVO,
    position: string,
  ) {
    const parent = findNodeById(tree, targetElement.parentItem);
    if (isAdd) {
      eventItem.trackChangeAction = LEOS_TC_INSERT_ACTION;
      eventItem.indentOriginIndentLevel = '-1';
      switch (eventItem.tagName) {
        case 'DIVISION': {
          break;
        }
        case 'CROSS_HEADING': {
          eventItem.numberingType = 'NONE';
          break;
        }
        case 'ARTICLE': {
          eventItem.tocItemType = 'REGULAR';
          eventItem.heading = this.translateService.instant(
            'toc.item.type.regular.article.heading',
          );
        }
      }
    } else if (
      targetElement.softMoveTo === null ||(
        (eventItem.elementNumberId != null && targetElement.softMoveTo !== eventItem.elementNumberId.toString())
        || (eventItem.elementNumberId == null && targetElement.softMoveTo !== eventItem.id.toString())
      )
    ) {
      eventItem.trackChangeAction = LEOS_TC_MOVE_ACTION;
    } else if (
      targetElement.softMoveTo !== null && (
        (eventItem.elementNumberId != null && targetElement.softMoveTo === eventItem.elementNumberId.toString())
      || (eventItem.elementNumberId == null && targetElement.softMoveTo === eventItem.id.toString())
      )
    ) {
      eventItem.trackChangeAction = LEOS_TC_MOVE_TO_ORIGIN_ACTION;
    }
    this.tocEditService.performAddOrMoveAction(
      isAdd,
      tree,
      eventItem,
      targetElement,
      parent,
      position,
    );
  }

  private setupResizeObserver() {
    const widthBS = new BehaviorSubject<number>(0);
    this.resizeObserver = new ResizeObserver((entries) => {
      widthBS.next(entries[0].contentRect.width);
    });

    widthBS
      .pipe(debounceTime(250), distinctUntilChanged(), takeUntil(this.destroy$))
      .subscribe(() => this.clearNodeTooltips());
    this.resizeObserver.observe(this.treeContainer.nativeElement);
  }

  private clearNodeTooltips() {
    this.tooltipTimers.forEach((t) => window.clearTimeout(t));
    this.tooltips.clear();
  }

  private updateNodeTooltip(node: TableOfContentItemVO) {
    const timer = window.requestAnimationFrame(() => {
      this.tooltips.set(node, this.createNodeTooltip(node));
      this.tooltipTimers.delete(timer);
    });
    this.tooltipTimers.add(timer);
  }

  private createNodeTooltip(node: TableOfContentItemVO) {
    const labelEl: HTMLElement = this.treeContainer.nativeElement.querySelector(
      `#node-label-${node.id}`,
    );
    const isLabelTextTruncated =
      labelEl && labelEl.offsetWidth < labelEl.scrollWidth;
    const labelWithoutSpans = node.label.replace(
      /<span[^>]*>([^<]+)<\/span>/g,
      '$1',
    );
    return isLabelTextTruncated
      ? this.truncateLabelText(labelWithoutSpans)
      : '';
  }

  private truncateLabelText(label: string): string {
    if (label.length > MAX_TRUNCATION_LIMIT) {
      return label.substring(0, MAX_TRUNCATION_LIMIT) + '…';
    }
    return label;
  }

  /** Persist the height of the tree while it is being rendered. */
  private persistTreeHeight() {
    this.cancelPendingPersistTreeHeight?.();

    const treeEl = this.treeElRef?.nativeElement;
    if (!treeEl) {
      return;
    }

    const height = treeEl.getBoundingClientRect().height;
    treeEl.style.minHeight = height + 'px';

    // Wait until angular zone has no more tasks in queue - ie tree has
    // finished rendering - before restoring height
    const sub = this.zoneOnStable$.subscribe(() => {
      this.cancelPendingPersistTreeHeight?.();
      treeEl.style.minHeight = '';
    });

    this.cancelPendingPersistTreeHeight = () => {
      sub.unsubscribe();
      this.cancelPendingPersistTreeHeight = undefined;
    };
  }
}

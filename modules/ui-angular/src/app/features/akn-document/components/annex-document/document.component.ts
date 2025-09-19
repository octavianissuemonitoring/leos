import { DOCUMENT, NgClass } from '@angular/common';
import {
  AfterViewInit,
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  ElementRef,
  Inject,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  SimpleChanges,
  ViewChild,
} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import {BehaviorSubject, combineLatest, Subject, take, takeUntil} from 'rxjs';

import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { TrackChangesActionsService } from '@/features/akn-document/services/track-changes-actions.service';
import { CoEditionServiceWS } from '@/shared/services/coEdition.websocket.service';
import { DocumentService } from '@/shared/services/document.service';
import { EnvironmentService } from '@/shared/services/enviroment.service';
import {ProposalMilestonesService} from "@/shared/services/proposal-milestones.service";
import { ZoombarService } from '@/shared/services/zoombar.service';
import { DomSanitizer } from '@angular/platform-browser';
import { SecurityContext } from '@angular/core';

import { TableOfContentService } from '../../services/table-of-content.service';
import {ContributionVO} from "@/shared/models/contribution-vo.model";
import {MOVE_PREFIX, REVISION_PREFIX} from "@/shared/constants/fork-merge.constants";
import {LoadingService} from "@/shared/services/loading.service";
import {CoEditionUpdate} from "@/shared/models/coEditionVO.model";
import {getUserDetails, UserDetails} from "@eui/base";
import {Store} from "@ngrx/store";
import {MergeContributionsService} from "@/features/akn-document/services/merge-contributions.service";
import {AnalysisResults} from "@/shared/models/leos.ai.model";

const MAIN_CONTAINER_WIDTH = 500.6;

@Component({
  selector: 'app-document',
  templateUrl: './document.component.html',
  styleUrls: ['./document.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DocumentComponent
  implements OnInit, AfterViewInit, OnDestroy, OnChanges
{
  @Input() containerId: string;
  @Input() mainContainerId: string;
  @Input() containerClass: NgClass['ngClass'] = '';
  @Input() documentType: string;
  @Input() xml: string;
  @Input() readonly = true;
  @Input() contributionView = false;
  @Input() isDoubleCompare = false;
  @Input() contribution: ContributionVO;
  @ViewChild('container', { static: true })
  containerElRef: ElementRef<HTMLDivElement>;
  @ViewChild('zoomScrollbar', { static: true })
  zoomScrollbarRef: ElementRef<HTMLDivElement>;
  documentStyle = {};

  paddingLeft: string;
  zoomLevel: number;
  docUpdating = false;
  user: UserDetails;
  private bookmarkMutationObserver?: MutationObserver;
  private destroy$: Subject<any> = new Subject();
  private isCNInstance = false;
  private waitUntil;

  constructor(
    private ckeditorService: CKEditorService,
    @Inject(DOCUMENT) private document: Document,
    private documentService: DocumentService,
    private coEditionWSService: CoEditionServiceWS,
    private translate: TranslateService,
    private trackChangesActionsService: TrackChangesActionsService,
    private tableOfContentService: TableOfContentService,
    private environmentService: EnvironmentService,
    private zoombarService: ZoombarService,
    private changeDetectorRef: ChangeDetectorRef,
    private milestoneService: ProposalMilestonesService,
    private domSanitizer: DomSanitizer,
    private loadingService: LoadingService,
    private store: Store<any>,
    private mergeContributionService: MergeContributionsService,
  ) {
    this.waitUntil = (condition) => {
      return new Promise<void>((resolve, reject) => {
        const interval = setInterval(() => {
          if (!condition()) {
            return;
          }

          clearInterval(interval);
          resolve();
        }, 1000);

        setTimeout(() => {
          clearInterval(interval);
          reject('Timeout waiting for update');
        }, 60000);
      });
    };

    this.isCNInstance = this.environmentService.isCouncil();

    this.milestoneService.requestStoredDocumentAnnotations$.pipe(takeUntil(this.destroy$)).subscribe((request) => {
      if (request && request.uri && request.uri.includes(REVISION_PREFIX) && this.contributionView && this.contribution) {
        this.milestoneService.sendRequestStoredDocumentAnnotationsFromVersionedRef(this.contribution.proposalRef, this.contribution.legFileName, this.contribution.versionedReference, false, request.dbg);
      } else if (request && request.uri && !request.uri.includes(REVISION_PREFIX) && !this.contributionView) {
        this.milestoneService.sendEmptyStoredDocumentAnnotations(request.dbg);
      }
    });

    this.zoomLevel = this.zoombarService.getZoomLevel(this.mainContainerId);

    this.zoombarService.zoomChange
      .pipe(takeUntil(this.destroy$))
      .subscribe((event) => {
        if (event.mainContainerId === this.mainContainerId) {
          this.handleZoomChange(event);
          this.changeDetectorRef.markForCheck();
        }
      });

    this.store
      .select(getUserDetails)
      .pipe(take(1))
      .subscribe((state) => (this.user = state));
  }

  ngOnDestroy(): void {
    this.documentService.setIsEditorOpen(false);
    this.bookmarkMutationObserver?.disconnect();
    if (!this.readonly) {
      this.documentService.clearDocumentState();
    }
    this.destroy$.next('');
    this.destroy$.complete();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (
      this.readonly &&
      'xml' in changes &&
      changes.xml.currentValue !== undefined
    ) {
      this.xml = changes.xml.currentValue;
      this.loadDocument(this.xml);
      this.ckeditorService.refreshStateSpecificConnectors();
    }
  }

  ngOnInit(): void {
    this.documentService.aiAnalysisResults$.subscribe((analysisResults) => this.insertPrefillElementsInDom(analysisResults))
    if (!this.readonly) {
      this.documentService.refreshView$
        .pipe(takeUntil(this.destroy$))
        .subscribe((documentView) => {
          if (documentView && !this.contributionView) {
            this.loadDocument(documentView.editableXml);
          }
        });

      this.documentService.reloadTrigger$
        .pipe(takeUntil(this.destroy$))
        .subscribe((trigger) => trigger !== 0 && this.loadDocument(this.xml));

      this.documentService.updateElementContent$
        .pipe(takeUntil(this.destroy$))
        .subscribe((data) => {
          data && this.updateElementContent({
            documentRef: data.documentRef,
            elementId: data.elementId,
            elementType: data.elementType,
            elementFragment: data.elementFragment,
            presenterId: this.coEditionWSService.presenterId,
            alternateElementId: null,
            isClosing: data.isClosing,
            isSaved: data.isSaved
          });
        });

      this.documentService.getElementContent$
        .pipe(takeUntil(this.destroy$))
        .subscribe((data) => {
          this.documentService.getElementContentResponse$ =
            new BehaviorSubject<{
              elementId: string;
              elementType: string;
              elementFragment: string;
            }>(this.getElementContent(data)).asObservable();
        });

      this.documentService.resetZoom$
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.resetZoom();
        });

      this.coEditionWSService.shouldReloadAfterUpdate
        .pipe(takeUntil(this.destroy$))
        .subscribe((coEditionUpdate) => {
          if (coEditionUpdate) {
            if (coEditionUpdate.infoType === 'DOCUMENT_UPDATED' || coEditionUpdate.infoType === 'DOCUMENT_CONTRIBUTION_UPDATED') {
              this.docUpdating = true;
            }
            if (coEditionUpdate.infoType === 'DOCUMENT_CONTRIBUTION_UPDATED') {
              const newElement = coEditionUpdate.updatedElements.find((elt) => this.document.getElementById(elt.elementId) == null);
              if (newElement || coEditionUpdate.updatedElements.length === 0) {
                this.documentService.reloadDocument();
              } else {
                this.mergeContributionService.getContributions();
              }
            }
            if (
              coEditionUpdate.updatedElements &&
              coEditionUpdate.updatedElements.length > 0
            ) {
              coEditionUpdate.updatedElements.forEach((element) => {
                if (element.alternateElementId === 'null') {
                  element.alternateElementId = null;
                }
                this.updateElementContent({
                  documentRef: coEditionUpdate.documentId,
                  elementId: element.elementId,
                  elementType: element.elementTagName,
                  elementFragment: element.elementFragment,
                  presenterId: coEditionUpdate.presenterId,
                  alternateElementId: element.alternateElementId,
                  isClosing: false,
                  isSaved: false,
                });
              });
              this.documentService.reloadView();
              this.tableOfContentService.reload();
              this.ckeditorService.refreshStateSpecificConnectors();
            } else {

              if (coEditionUpdate.user.login !== this.user.login){
                this.tableOfContentService.showRefreshWarning();
              }

              const ckeditorsOpen = this.document.querySelectorAll('.cke_editable');
              if (!ckeditorsOpen || ckeditorsOpen.length === 0) {
                this.documentService.reloadDocument();
              }
            }
          }
        });
    }
  }

  ngAfterViewInit(): void {
    // handle case Memorandum for CN which is required to be readOnly
    if (
      this.readonly &&
      this.environmentService.isCouncil() &&
      this.documentType === 'memorandum'
    ) {
      this.documentService.documentView$
        .pipe(takeUntil(this.destroy$))
        .subscribe((documentView) => {
          if (documentView && !this.contributionView) {
            this.loadDocument(documentView.editableXml);
          }
          this.ckeditorService.initUserGuidanceStandalone();
        });
    }

    if (!this.readonly) {
      this.documentService.documentView$
        .pipe(takeUntil(this.destroy$))
        .subscribe((documentView) => {
          if (documentView && !this.contributionView) {
            this.loadDocument(documentView.editableXml);
          }
        });
    }
    this.documentService.setDidDocumentLoadAndRender(true);
    if (!this.readonly) {
      this.interceptAndProcessBookmarkLink();
      combineLatest([this.documentService.documentConfig$, this.documentService.permissions$])
          .pipe(takeUntil(this.destroy$))
          .subscribe(([config, permissions]) => {
            if(permissions != null && permissions.length > 0) {
              this.ckeditorService.init();
            }
          });
      this.coEditionWSService
        .getDocCoEditionInfo()
        .pipe(takeUntil(this.destroy$))
        .subscribe((coEdits) => {
          this.coEditionWSService.showElementsBeingEdited(coEdits);
        });
      this.coEditionWSService
        .getPostProcessingCoEditionInfo()
        .pipe(takeUntil(this.destroy$))
        .subscribe((coEditionUpdate) => {
          if (!!coEditionUpdate && coEditionUpdate.documentId === this.documentService.documentRef) {
            this.waitUntil(() => !this.docUpdating)
              .then(() => {
                this.updateElementsInContent(coEditionUpdate);
                this.loadingService.showPostProcessingEnded();
              })
              .catch((error) => {
                this.docUpdating = false;
              })
          }
        });
      this.initTrackChangesActions();
    }
  }

  initTrackChangesActions() {
    this.trackChangesActionsService.show.next({
      trackChanges: this.document.querySelectorAll(
        this.trackChangesActionsService.getSelector(),
      ),
    });
  }

  handleZoomChange(event: { zoomLevel: number }) {
    this.zoomLevel = event.zoomLevel;
    const scaleFactor = event.zoomLevel / 100;

    this.documentStyle = {
      transform: `scale(${scaleFactor})`,
      transformOrigin: 'center top',
    };

    const zoomedDocumentHeight = MAIN_CONTAINER_WIDTH * scaleFactor;
    this.containerElRef.nativeElement.style.height = `${zoomedDocumentHeight}px`;
    this.updatePadding();
  }

  updatePadding() {
    if (this.zoomLevel >= 100 && this.zoomLevel <= 137) {
      const scalePaddingFactor = 8;
      const additionalZoom = this.zoomLevel - 100;
      this.paddingLeft = `${additionalZoom * scalePaddingFactor}px`;
    } else if (this.zoomLevel >= 137) {
      const scalePaddingFactor = 8;
      const additionalZoom = this.zoomLevel - 100;
    } else {
      this.paddingLeft = '0px';
    }
  }

  resetZoom(): void {
    this.zoomLevel = 100;
    this.handleZoomChange({ zoomLevel: 100 });
    this.zoombarService.setZoomLevel(this.mainContainerId, 100);
  }

  private loadDocument(xml: string) {
    this.documentService.clearPendingSavingElements();
    this.xml = this.cleanupAndSerializeXML(xml);
    this.containerElRef.nativeElement.innerHTML = this.xml;
    this.docUpdating = false;
    if (!this.isCNInstance) {
      this.documentService.setDidDocumentLoadAndRender(true);
    }
    if (!this.readonly) {
      this.coEditionWSService.showElementsBeingEdited(
        this.coEditionWSService.getDocCoEditionInfoData()
      );
      this.initTrackChangesActions();
      this.ckeditorService.refreshStateAllAvailableConnectors();
    }
  }

  private cleanupAndSerializeXML(xml: string, akomantosoId?: string) {
    const parser = new DOMParser();
    const xmlDoc = parser.parseFromString(xml, 'text/html');
    const akomantosoEl = xmlDoc.querySelector('akomantoso');

    if (!akomantosoEl) return xml;
    if (this.documentType && this.documentType !== 'coverPage' && akomantosoEl) {
      akomantosoEl
        .querySelectorAll('meta, coverPage')
        .forEach((el) => el.remove());

      akomantosoEl.querySelectorAll('docPurpose').forEach((el) => {
        if (el.textContent) {
          el.querySelectorAll("del").forEach(e => e.parentNode.removeChild(e));
          el.innerHTML = this.domSanitizer.sanitize(SecurityContext.HTML, el.textContent) || '';
        }
      });
    }

    if (akomantosoId) {
      akomantosoEl.id = akomantosoId;
    }
    return akomantosoEl.outerHTML;
  }

  private updateElementsInContent(coEditionUpdate: CoEditionUpdate) {
    if (coEditionUpdate
      && coEditionUpdate.updatedElements
      && coEditionUpdate.updatedElements.length > 0
      && coEditionUpdate.documentId === this.documentService.documentRef) {
      for (let elt of coEditionUpdate.updatedElements) {
        this.updateElementContent({
          documentRef: this.documentService.documentRef,
          elementId: elt.elementId,
          elementType: elt.elementTagName,
          elementFragment: elt.elementFragment,
          presenterId: this.coEditionWSService.presenterId,
          alternateElementId: null,
          isClosing: false,
          isSaved: false,
        });
      }
    }
  }

  private reloadElements(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
    isClosing: boolean;
  }) {
    this.updateElementInXml(data);
    this.updateElementInDom(data);
    this.documentService.removeFromPendingSavingElements(data.elementId);
  }

  private updateElementContent(data: {
    documentRef: string;
    elementId: string;
    elementType: string;
    elementFragment: string;
    presenterId: string,
    alternateElementId: string,
    isClosing: boolean;
    isSaved: boolean;
  }) {
    if (!data || (data.documentRef !== this.documentService.documentRef)) {
      return;
    }
    const ckeditorsOpen = this.document.querySelectorAll('.cke_editable');
    if (ckeditorsOpen && ckeditorsOpen.length > 0) {
      const ckeditorOpen = ckeditorsOpen.item(0);
      const elementInEditor = ckeditorOpen.querySelector(`#${data.elementId}`);
      if (!elementInEditor) {
        this.reloadElements(data);
      } else if (data.isClosing && !data.isSaved) {
        if (this.shouldReloadDocument(data) || this.documentService.isToRestoreOrToRemoveData ) {
          this.documentService.reloadDocument();
          this.documentService.isToRestoreOrToRemoveData = false;
        } else {
          this.reloadElements(data)
        }
      } else if (this.coEditionWSService.presenterId !== data.presenterId) {
        this.documentService.isReloadRequired = true;
      } else if(this.isToRestoreOrToRemoveData(data)){
        this.documentService.isToRestoreOrToRemoveData = true;
      }
    } else {
      if (this.shouldReloadDocument(data) || this.documentService.isToRestoreOrToRemoveData) {
        this.documentService.reloadDocument();
        this.documentService.isToRestoreOrToRemoveData = false;
      } else {
        this.reloadElements(data);
      }
      this.documentService.reloadConnectors(data, true);
      if(this.documentService.isTrackChangesEnabled()){
        this.ckeditorService.refreshStateSoftActionsConnector();
      }
    }
    this.initTrackChangesActions();
  }

  private shouldReloadDocument(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
    alternateElementId: string;
    documentRef: string;
  }) {
    return this.isCNInstance || this.authorialNotesUpdated(data) || this.isElementDepthUpdated(data) ||
      this.isSplitParagraphs(data) || this.isAlternateArticle(data) || this.isMovedElement(data)
      || this.isAnnexParagraphUpdated(data) || this.isToRestoreOrToRemoveData(data);
  }

  private isToRestoreOrToRemoveData(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    return !data.elementFragment || ['leos:id-to-be-restored', 'leos:id-to-be-removed'].some(attr => data.elementFragment.includes(attr));
  }

  private isAnnexParagraphUpdated(data: {
    elementId: string;
    elementType: string;
    documentRef: string;
  }) {
    return this.docUpdating && data.elementType === 'paragraph' && data.documentRef.startsWith('ANNEX');
  }

  private isMovedElement(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    return data.elementId.includes(MOVE_PREFIX);
  }

  private authorialNotesUpdated(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    const parser = new DOMParser();
    const doc = parser.parseFromString(this.xml, 'text/html');
    const docFragment = parser.parseFromString(this.cleanForView(data.elementFragment), 'text/html');
    const xmlElement = doc.getElementById(data.elementId);
    const authorialNotesXmlWithId = xmlElement?.querySelectorAll("authorialNote[id]");
    const authorialNotesFragmentWithId = docFragment?.querySelectorAll("authorialNote[id]");
    if(!!authorialNotesXmlWithId && !!authorialNotesFragmentWithId) {
      if(authorialNotesXmlWithId.length !== authorialNotesFragmentWithId.length) {
        return true;
      }
      for(let i = 0; i < authorialNotesXmlWithId.length; i++) {
        let authNoteXml = authorialNotesXmlWithId.item(i);
        const authNoteFragment = Array.from(authorialNotesFragmentWithId).find(node => (node as HTMLElement).id === authNoteXml.id) as HTMLElement;
        if(!!authNoteFragment && authNoteXml.textContent !== authNoteFragment.textContent) {
          return true;
        }
      }
    }
    return false;
  }

  private isSplitParagraphs(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    const parser = new DOMParser();
    const doc = parser.parseFromString(this.xml, 'text/html');
    const paragraphsWithoutId = doc.querySelectorAll("paragraph:not([id])");
    return data.elementType === 'paragraph' && paragraphsWithoutId.length > 0;
  }

  private isElementDepthUpdated(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    const parser = new DOMParser();
    const doc = parser.parseFromString(this.xml, 'text/html');
    const docFragment = parser.parseFromString(this.cleanForView(data.elementFragment), 'text/html');
    const xmlElement = doc?.getElementById(data.elementId);
    const xmlElementDepth = xmlElement?.getAttribute("leos:depth");
    const fragmentElement = docFragment?.getElementById(data.elementId);
    const fragmentElementDepth = fragmentElement?.getAttribute("leos:depth");
    return !!xmlElementDepth && !!fragmentElementDepth && (xmlElementDepth !== fragmentElementDepth);
  }

  private isAlternateArticle(data: {
    alternateElementId: string;
  }) {
    return data.alternateElementId !== 'null' && data.alternateElementId !== null;
  }

  private updateElementInXml(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    if (data && data.elementId && data.elementType) {
      const parser = new DOMParser();
      const doc = parser.parseFromString(this.xml, 'text/html');
      const xmlElement = doc.getElementById(data.elementId);
      if (xmlElement) {
        xmlElement.outerHTML = this.cleanForView(data.elementFragment);
        this.xml = doc.documentElement.outerHTML;
      }
    }
  }

  private updateElementInDom(data: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }) {
    if (data && data.elementId && data.elementType) {
      const htmlElement = this.document.getElementById(data.elementId);
      if (htmlElement) {
        htmlElement.outerHTML = this.cleanForView(data.elementFragment);
        this.handleInternalReferences(data.elementId);
      }
    }
  }

  private handleInternalReferences(elementId: string) {
    const htmlElement = this.document.getElementById(elementId);
    if(!!htmlElement) {
      Array.from(htmlElement.getElementsByTagName('ref')).forEach( (internalReference) => {
        const href = internalReference.getAttribute('href');
        const refId = href.substring(href.indexOf('/') + 1);
        internalReference.setAttribute('onclick', 'LEOS.scrollTo(\'' + refId + '\');');
      });
    }
  }

  private getElementContent(data: { elementId: string; elementType: string }): {
    elementId: string;
    elementType: string;
    elementFragment: string;
  } {
    if (data && data.elementId) {
      const parser = new DOMParser();
      const doc = parser.parseFromString(this.xml, 'text/html');
      const elt = doc.getElementById(data.elementId);
      return {
        elementId: data.elementId,
        elementType: elt.nodeName.toLowerCase(),
        elementFragment:
          elt === null ? null : this.cleanForTransformation(elt.outerHTML)
      };
    } else {
      return {
        elementId: null,
        elementType: null,
        elementFragment: null
      };
    }
  }

  private cleanForTransformation(content: string): string {
    if (!content) {
      content = '';
    }
    return content
      .replaceAll('<aknp ', '<p ')
      .replaceAll('</aknp>', '</p>')
      .replaceAll(' id=', ' xml:id=')
      .replaceAll('<akntitle ', '<title ')
      .replaceAll('</akntitle>', '</title>');
  }

  private cleanForView(content: string): string {
    if (!content) {
      content = '';
    }
    return content
      .replaceAll('<p ', '<aknp ')
      .replaceAll('</p>', '</aknp>')
      .replaceAll(' xml:id=', ' id=')
      .replaceAll('<title ', '<akntitle ')
      .replaceAll('</title>', '</akntitle>');
  }

  /**
   * Intercept the bookmark link element and replace the hardcoded text using
   * the translation service and the icon with an eui-icon.
   */
  private interceptAndProcessBookmarkLink() {
    const isBookmarkLinkElement = (n: Node): n is Element =>
      n instanceof Element && n.classList.contains('bookmark-link');
    const callback: MutationCallback = (mutationList, observer) => {
      const bookmarkLinkEl = mutationList
        .filter((ml) => ml.type === 'childList')
        .flatMap((ml) => Array.from(ml.addedNodes))
        .find(isBookmarkLinkElement);
      if (bookmarkLinkEl) {
        // set translated text
        const bookmarkTextEl = bookmarkLinkEl.querySelector('.bookmark-text');
        this.translate
          .stream('page.editor.bookmark-text')
          .pipe(takeUntil(this.destroy$))
          .subscribe((text: string) => {
            bookmarkTextEl.textContent = text;
          });
        // set eui-icon
        const bookmarkIconEl = bookmarkLinkEl.querySelector('.bookmark-icon');
        bookmarkIconEl.textContent = '';
        bookmarkIconEl.classList.add('eui-icon', 'eui-icon-edit');
      }
    };

    this.bookmarkMutationObserver = new MutationObserver(callback);
    this.bookmarkMutationObserver.observe(this.containerElRef.nativeElement, {
      childList: true,
      subtree: true,
    });
  }

  private createElementFromHTML(htmlString) {
    let div = document.createElement('div');
    div.innerHTML = htmlString.trim();
    return div.firstChild;
  }

  private insertPrefillElementsInDom(data: AnalysisResults) {
    if (!data) {
      return;
    }
    if (data.descGenerationResults && data.descGenerationResults.length > 0) {
      let nodesSnapshot = document.evaluate("//guidance[@id='guidance-desc_generation_guidance']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      let str = "<guidance id='guidance-desc_generation_guidance' class='guidance-green-block'>" +
        "<table id='desc_generation_guidance'><tbody>";
      str += "<tr>";
      str += "<td><b>Reference to the requirement</b></td>";
      str += "<td><b>Requirement description</b></td>";
      str += "<td><b>Actors affected or concerned by the requirement</b></td>";
      str += "<td><b>High-level Processes</b></td>";
      str += "<td><b>Categories</b></td>";
      str += "</tr>";
      for (const result of data.descGenerationResults) {
        str += "<tr>";
        str += "<td>" + result.eId + "</td>";
        str += "<td>" + result.description + "</td>";
        str += "<td>" + result.actors.join(', ') + "</td>";
        str += "<td>" + result.high_level_process + "</td>";
        str += "<td></td>";
        str += "</tr>";
      }
      str += "</tbody></table></guidance>";
      const iaGuidance = this.createElementFromHTML(str);
      let level = new XPathEvaluator()
        .createExpression("(//level)[45]")
        .evaluate(document, XPathResult.FIRST_ORDERED_NODE_TYPE)
        .singleNodeValue;
      if (level) {
        level.parentNode.insertBefore(iaGuidance, level.nextSibling);
      }
    }
    if (data.dataGenerationResults && data.dataGenerationResults.length > 0) {
      let nodesSnapshot = document.evaluate("//guidance[@id='guidance-data_generation_guidance']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      let str = "<guidance id='guidance-data_generation_guidance' class='guidance-green-block'>" +
        "<table id='data_generation_guidance'><tbody>";
      str += "<tr>";
      str += "<td><b>Type of data</b></td>";
      str += "<td><b>Reference to the requirement(s)</b></td>";
      str += "<td><b>Standard and/or specification (if applicable)</b></td>";
      str += "</tr>";
      for (const result of data.dataGenerationResults) {
        str += "<tr>";
        str += "<td>" + result.type_of_data + "</td>";
        str += "<td>" + result.eId.join(', ') + "</td>";
        str += "<td>" + result.standard.join(', ') + "</td>";
        str += "</tr>";
      }
      str += "</tbody></table></guidance>";
      const iaGuidance = this.createElementFromHTML(str);
      let level = new XPathEvaluator()
        .createExpression("(//level)[46]/subparagraph[2]")
        .evaluate(document, XPathResult.FIRST_ORDERED_NODE_TYPE)
        .singleNodeValue;
      if (level) {
        level.parentNode.insertBefore(iaGuidance, level.nextSibling);
      }
    }
    if (data.solutionsGenerationResults && data.solutionsGenerationResults.length > 0) {
      let nodesSnapshot = document.evaluate("//guidance[@id='guidance-solutions_generation_guidance']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      let str = "<guidance id='guidance-solutions_generation_guidance' class='guidance-green-block'>" +
        "<table id='solutions_generation_guidance'><tbody>";
      str += "<tr>";
      str += "<td><b>Digital solution</b></td>";
      str += "<td><b>Reference(s) to the requirement(s)</b></td>";
      str += "<td><b>Main mandated functionalities</b></td>";
      str += "<td><b>Responsible body</b></td>";
      str += "<td><b>How is accessibility catered for?</b></td>";
      str += "<td><b>How is reusability considered?</b></td>";
      str += "<td><b>Use of AI technologies (if applicable)</b></td>";
      str += "</tr>";
      for (const result of data.solutionsGenerationResults) {
        str += "<tr>";
        str += "<td>" + result.digital_solution + "</td>";
        str += "<td>" + result.eId.join(', ') + "</td>";
        str += "<td>" + result.functionalities.join(', ') + "</td>";
        str += "<td>" + result.responsible_actor + "</td>";
        str += "<td></td>";
        str += "<td></td>";
        str += "<td></td>";
        str += "</tr>";
      }
      str += "</tbody></table></guidance>";
      const iaGuidance = this.createElementFromHTML(str);
      let level = new XPathEvaluator()
        .createExpression("(//level)[47]/subparagraph[2]")
        .evaluate(this.document, XPathResult.FIRST_ORDERED_NODE_TYPE)
        .singleNodeValue;
      if (level) {
        level.parentNode.insertBefore(iaGuidance, level.nextSibling);
      }
    }
    if (data.interGenerationResults && data.interGenerationResults.length > 0) {
      let nodesSnapshot = document.evaluate("//guidance[@id='guidance-inter_generation_guidance']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      nodesSnapshot = document.evaluate("//guidance[@id='guidance-inter_generation_guidance1']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      let str = "<guidance id='guidance-inter_generation_guidance' class='guidance-green-block'>";
      str += "<table id='inter_generation_guidance'><tbody>";
      str += "<tr>";
      str += "<td><b>Digital public service or category of digital public services</b></td>";
      str += "<td><b>Description</b></td>";
      str += "<td><b>Reference(s) to the requirement(s)</b></td>";
      str += "<td><b>Interoperable Europe Solution(s)</b></td>";
      str += "<td><b>Other interoperability solution(s)</b></td>";
      str += "</tr>";
      for (const result of data.interGenerationResults) {
        str += "<tr>";
        str += "<td>" + result.digital_public_service + "</td>";
        str += "<td>" + result.description + "</td>";
        str += "<td>" + result.eId?.join(', ') + "</td>";
        str += "<td>" + result.interoperable_europe_solutions + "</td>";
        str += "<td>" + result.other_interoperability_solutions + "</td>";
        str += "</tr>";
      }
      str += "</tbody></table>";
      str += "</guidance>";
      const iaGuidance = this.createElementFromHTML(str);
      let level = new XPathEvaluator()
        .createExpression("(//level)[48]/subparagraph[2]")
        .evaluate(this.document, XPathResult.FIRST_ORDERED_NODE_TYPE)
        .singleNodeValue;
      if (level) {
        level.parentNode.insertBefore(iaGuidance, level.nextSibling);
      }
      if (data.interGenerationResults.length > 0) {
        const result = data.interGenerationResults[0];
        let str1 = "<guidance id='guidance-inter_generation_guidance1' class='guidance-green-block'>";
        str1 += "<table id='inter_generation_guidance'" + result.id + "><tbody>";
        str1 += "<tr>";
        str1 += "<td><b>Assessment</b></td>";
        str1 += "<td><b>Measure(s)</b></td>";
        str1 += "<td><b>Potential remaining barriers</b></td>";
        str1 += "</tr>";
        str1 += "<tr>";
        str1 += "<td><b>Alignment with existing digital and sectorial policies.</b></td>";
        str1 += "<td>" + result.legal_interoperability_measures.policies.join(', ') + "</td>";
        str1 += "<td>" + result.legal_interoperability_measures.legal_barriers.join(', ') + "</td>";
        str1 += "</tr>";
        str1 += "<tr>";
        str1 += "<td><b>Organisational measures for a smooth cross-border digital public</b></td>";
        str1 += "<td>" + result.organisational_interoperability_measures.measures.join(', ') + "</td>";
        str1 += "<td>" + result.organisational_interoperability_measures.organisational_barriers.join(', ') + "</td>";
        str1 += "</tr>";
        str1 += "<tr>";
        str1 += "<td><b>Measures taken to ensure a shared understanding of the data.</b></td>";
        str1 += "<td>" + result.semantic_interoperability_measures.measures.join(', ') + "</td>";
        str1 += "<td>" + result.semantic_interoperability_measures.semantic_barriers.join(', ') + "</td>";
        str1 += "</tr>";
        str1 += "<tr>";
        str1 += "<td><b>Use of commonly agreed open technical specifications and standards.</b></td>";
        str1 += "<td>" + result.technical_interoperability_measures.measures.join(', ') + "</td>";
        str1 += "<td>" + result.technical_interoperability_measures.technical_barriers.join(', ') + "</td>";
        str1 += "</tr>";
        str1 += "</tbody></table>";
        str1 += "</guidance>";
        const iaGuidance1 = this.createElementFromHTML(str1);
        let level1 = new XPathEvaluator()
          .createExpression("(//level)[48]/subparagraph[5]")
          .evaluate(this.document, XPathResult.FIRST_ORDERED_NODE_TYPE)
          .singleNodeValue;
        if (level1) {
          level1.parentNode.insertBefore(iaGuidance1, level1.nextSibling);
        }
      }
    }
    if (data.dataFlowsGenerationResults && data.dataFlowsGenerationResults.length > 0) {
      let nodesSnapshot = document.evaluate("//guidance[@id='guidance-flows_generation_guidance']", document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null );
      for ( let i=0 ; i < nodesSnapshot.snapshotLength; i++ ){
        nodesSnapshot.snapshotItem(i).parentNode.removeChild(nodesSnapshot.snapshotItem(i));
      }
      let str = "<guidance id='guidance-flows_generation_guidance' class='guidance-green-block'>";
      str += "<table id='flows_generation_guidance'><tbody>";
      str += "<tr>";
      str += "<td><b>Type of data</b></td>";
      str += "<td><b>Reference(s) to the requirement(s)</b></td>";
      str += "<td><b>Actors who provide the data</b></td>";
      str += "<td><b>Actors who receive the data</b></td>";
      str += "<td><b>Trigger for the data exchange</b></td>";
      str += "<td><b>Frequency</b></td>";
      str += "</tr>";
      for (const result of data.dataFlowsGenerationResults) {
        str += "<tr>";
        str += "<td></td>";
        str += "<td>" + result.eId.join(', ') + "</td>";
        str += "<td>" + result.addresser + "</td>";
        str += "<td>" + result.addressee + "</td>";
        str += "<td>" + result.action_result + "</td>";
        str += "<td></td>";
        str += "</tr>";
      }
      str += "</tbody></table>";
      str += "</guidance>";
      const iaGuidance = this.createElementFromHTML(str);
      let level = new XPathEvaluator()
        .createExpression("(//level)[46]/subparagraph[13]")
        .evaluate(this.document, XPathResult.FIRST_ORDERED_NODE_TYPE)
        .singleNodeValue;
      if (level) {
        level.parentNode.insertBefore(iaGuidance, level.nextSibling);
      }
    }
  }

}

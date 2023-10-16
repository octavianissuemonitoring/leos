import {Injectable} from '@angular/core';
import {Subject} from 'rxjs';
import {HttpClient} from "@angular/common/http";
import {TableOfContentService} from "@/features/akn-document/services/table-of-content.service";
import {CoEditionServiceWS} from "@/shared/services/coEdition.websocket.service";
import {BlockDocumentEditorService} from "@/features/akn-document/services/block-document-editor.service";
import {DocumentViewResponse, RefreshElementResponse} from "@/shared/models/document-view-response.model";
import {apiBaseUrl} from "../../../../config";
import {DocumentService} from "@/shared/services/document.service";

export enum TrackChangeAction {
  ADD,
  DEL,
  MOVED_TO,
  MOVED_FROM
}

@Injectable()
export class TrackChangesActionsService{
  private MOVETO_PREFIX_ID = "moved_";

  public show:Subject<{trackChanges: NodeListOf<HTMLElement>}> = new Subject<{trackChanges: NodeListOf<HTMLElement>}>();

  public trackChangesAttrs = ["leos:uid", "leos:action", "leos:title", "leos:initial-num", "leos:softaction", "leos:softactionroot", "leos:softuser", "leos:softdate", "leos:softmove_to",  "leos:softmove_from", "leos:softmove_label"];
  constructor(
    private http: HttpClient,
    private tableOfContentService: TableOfContentService,
    private coEditionService: CoEditionServiceWS,
    private blockDocumentEditorService: BlockDocumentEditorService,
  ) {
  }

  getElementContent(xml:string, elementId: string) {
    const domParser = new DOMParser();
    const htmlElement = domParser.parseFromString(xml, 'text/html');
    return htmlElement.getElementById(elementId).outerHTML;
  }

  removeActionOnElement(elementContent: string) {
    let beforeIndex = elementContent.indexOf(">");
    let startingSubstring = elementContent.substring(0, beforeIndex);
    let updatedSubstring = startingSubstring;
    for (let attr of this.trackChangesAttrs) {
      const regex = new RegExp(attr + '="(.*?)"', "gm");
      const subst = ``;
      updatedSubstring = updatedSubstring.replaceAll(regex, subst);
    }
    return elementContent.replace(startingSubstring, updatedSubstring);
  }

  applyTrackChangeAction(trackChangeAction: TrackChangeAction, xml: string, elementData: {elementType: string, elementId: string}, docService: DocumentService) {
    let updatedElement;
    switch (trackChangeAction) {
      case TrackChangeAction.DEL:
        this.deleteElement(elementData, docService);
        break;
      case TrackChangeAction.ADD:
        updatedElement = this.getElementContent(xml, elementData.elementId);
        // Remove action on element
        updatedElement = this.removeActionOnElement(updatedElement);
        this.saveElement({elementId: elementData.elementId, elementType: elementData.elementType, elementFragment: updatedElement}, docService);
        break;
      case TrackChangeAction.MOVED_TO:
        this.deleteElement(elementData, docService);
        let elementId = elementData.elementId.replace(this.MOVETO_PREFIX_ID, "");
        updatedElement = this.getElementContent(xml, elementId);
        // Remove action on element
        updatedElement = this.removeActionOnElement(updatedElement);
        this.saveElement({elementId: elementId, elementType: elementData.elementType, elementFragment: updatedElement}, docService);
        break;
      case TrackChangeAction.MOVED_FROM:
        updatedElement = this.getElementContent(xml, elementId);
        // Remove action on element
        updatedElement = this.removeActionOnElement(updatedElement);
        this.saveElement({elementId: elementData.elementId, elementType: elementData.elementType, elementFragment: updatedElement}, docService);
        elementId = this.MOVETO_PREFIX_ID + elementData.elementId;
        this.deleteElement(elementData, docService);
        break;
    }
  }

  saveElement(elemData: {
    elementId: string;
    elementType: string;
    elementFragment: string;
  }, docService: DocumentService) {
    this.blockDocumentEditorService.setIsDocumentEditorBlocked(true);
    docService.setDidDocumentLoadAndRender(false);
    const documentRef = docService.documentRef;
    const documentType = docService.documentType;
    this.saveDocumentElement(
      documentRef,
      elemData.elementId,
      elemData.elementType,
      elemData.elementFragment,
      documentType,
    ).subscribe((response) => {
      this.tableOfContentService.reload();
      this.coEditionService.sendUpdateDocumentEvent(documentRef);
      docService.reloadDocument();
      this.blockDocumentEditorService.setIsDocumentEditorBlocked(false);
    });
  }

  deleteElement(elemData: {
    elementId: string;
    elementType: string;
  }, docService: DocumentService) {
    this.blockDocumentEditorService.setIsDocumentEditorBlocked(true);
    docService.setDidDocumentLoadAndRender(false);
    const documentRef = docService.documentRef;
    const documentType = docService.documentType;
    this.deleteDocumentElement(
      documentRef,
      elemData.elementType,
      elemData.elementId,
      documentType,
    ).subscribe((response) => {
      this.tableOfContentService.reload();
      this.coEditionService.sendUpdateDocumentEvent(documentRef);
      docService.reloadDocument();
      this.blockDocumentEditorService.setIsDocumentEditorBlocked(false);
    });
  }

  private saveDocumentElement(
    documentRef: string,
    elementId: string,
    elementType: string,
    elementFragment: string,
    documentType: string,
  ) {
    elementFragment = elementFragment.replaceAll('id', 'xml:id');
    return this.http.put<RefreshElementResponse>(
      `${apiBaseUrl}/secured/${documentType}/${documentRef}/element/${elementType}/${elementId}/save-element`,
      elementFragment,
      { headers: { 'Content-Type': 'text/plain; charset=utf-8' } },
    );
  }

  private deleteDocumentElement(
    documentRef: string,
    elementName: string,
    elementId: string,
    documentType: string,
  ) {
    return this.http.delete<DocumentViewResponse>(
      `${apiBaseUrl}/secured/${documentType}/${documentRef}/element/${elementName}/${elementId}`,
    );
  }
}

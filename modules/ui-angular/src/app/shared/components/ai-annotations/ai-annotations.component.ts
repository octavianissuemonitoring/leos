import { DOCUMENT } from '@angular/common';
import {
  AfterViewInit,
  Component,
  Inject,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges, ViewChild,
} from '@angular/core';
import {
  Subject,
} from 'rxjs';
import { DocumentService } from '@/shared/services/document.service';
import {LeosConfig, Permission} from "@/shared";
import {HttpClient} from "@angular/common/http";
import {DomSanitizer, SafeResourceUrl} from "@angular/platform-browser";
import {AppConfigService} from "@/core/services/app-config.service";
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";
import {DocumentViewResponse} from "@/shared/models/document-view-response.model";
import {scrollInParent} from "@/shared/utils";

export class DocInfo {
  private xml: string;
  private proposalRef: string;

  constructor(xml: string, proposalRef: string) {
    this.xml = xml;
    this.proposalRef = proposalRef;
  }

  getProposalRef(): string {
    return this.proposalRef;
  }

  getXml(): string {
    return this.xml;
  }
}

@Component({
  selector: 'app-ai-annotations',
  templateUrl: './ai-annotations.component.html',
  styleUrls: ['./ai-annotations.component.scss'],
})
export class AiAnnotationsComponent
  implements OnDestroy, AfterViewInit, OnChanges {
  @Input() documentId: string;
  @Input() connectedEntity?: string;
  @Input() containerId: any;
  @Input() permissions: Permission[] = [];
  @Input() proposalRef?: string;
  @Input() showGuideLinesButton = true;
  @Input() sidebarAppId?: string;
  @ViewChild('aiContainer', {static: true})
  iframeEl?: HTMLIFrameElement;
  aiBridge;

  private mutationObserver?: MutationObserver;
  private canvasMutationObserver?: MutationObserver;
  private canvasEl?: HTMLCanvasElement;
  private toggleBtnEl?: HTMLButtonElement;
  private conf: LeosConfig;
  private docInfo: DocInfo;

  url: SafeResourceUrl;

  private destroy$ = new Subject<void>();

  constructor(
    @Inject(DOCUMENT) private document: Document,
    private documentService: DocumentService,
    private appConfig: AppConfigService,
    protected http: HttpClient,
    protected domSanitizer: DomSanitizer,
    private translateService: TranslateService,
  ) {
    this.documentService.getDocXml().subscribe((dI: { xml: string, documentRef: string }) => {
      this.docInfo = new DocInfo(dI.xml, this.proposalRef);
      this._sendDocInfo();
    });
  }

  ngAfterViewInit() {
    this.appConfig.config.subscribe((conf) => {
      if (conf) {
        const lang = this.translateService.currentLang;
        this.url = this.domSanitizer.bypassSecurityTrustResourceUrl(conf.aiSidebarUrl + '?lang=' + lang);
        this.conf = conf;
      }
    });
    this.translateService.onLangChange.subscribe((value: LangChangeEvent) => {
      const lang = value.lang;
      this.url = this.domSanitizer.bypassSecurityTrustResourceUrl(this.conf.aiSidebarUrl + '?lang=' + lang);

    })
    let self = this;
    setTimeout(this.initializeHost, 1000, self, document, `${this.conf.aiClientUrl}/boot.bundle.js`);
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
    this.mutationObserver?.disconnect();
    this.canvasMutationObserver?.disconnect();
    this.canvasEl?.remove();
    this.canvasEl = null;
    this.iframeEl = null;
    this.toggleBtnEl = null;
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes.collapsed && changes.collapsed.previousValue !== undefined) {
      this.toggleBtnEl?.click();
    }
  }

  private _addScript(doc, url) {
    let script = doc.createElement('script');
    script.addEventListener('error', _onErrorLoad, false);
    script.type = 'text/javascript';
    script.src = url;
    script.async = true;
    doc.head.appendChild(script);

    function _onErrorLoad(event) {
      console.debug('Error occurred while loading script ', event);
    }
  }

  private initializeHost(self: AiAnnotationsComponent, doc, url) {
    self._configAiBridge(self);
    self._addHostConfig(doc);
    self._addScript(doc, url);
  }

  private _configAiBridge(self: AiAnnotationsComponent) {
    let that = this;
    let docContainerElt = document.querySelector(`#${self.containerId}`) as any;
    if (docContainerElt) {
      docContainerElt.aiBridge = {};
      docContainerElt.aiBridge.requestDocument = function () {
        if (docContainerElt.aiBridge.responseDocument) {
          docContainerElt.aiBridge.responseDocument(self.docInfo);
        }
      };
      docContainerElt.aiBridge.requestSelect = function (id) {
        if (id) {
          that.scrollTo(id);
        }
      };
      this.aiBridge = docContainerElt.aiBridge;
    }
  }

  private _sendDocInfo() {
    let docContainerElt = document.querySelector(`#${this.containerId}`) as any;
    if (docContainerElt && docContainerElt.aiBridge && docContainerElt.aiBridge.responseDocument) {
      docContainerElt.aiBridge.responseDocument(this.docInfo);
    }
  }

  private _addHostConfig(doc) {
    let script = doc.querySelector('script.js-leos-ai-config');
    let addElement = !script;
    if (script == null) {
      script = doc.createElement('script');
      script.type = 'application/json';
      script.className = 'js-leos-ai-config';
    }

    let aiUrl = new URL(this.conf.aiHost);
    let webSocketUrl = this.conf.aiHost.replace('https', 'wss').replace('http', 'ws') + "/ws";
    let innerHtmlJson = {
      "sidebarContainer": "aiContainer",
      "docContainer": `#${this.containerId}`,
      "uri": this.documentService.documentRef,
      "rpcAllowedOrigin": aiUrl.origin,
      "oauthClientId": "",
      "assetRoot": `${this.conf.aiClientUrl}`,
      "services": [{
        "authority": "edit",
        "apiUrl": `${this.conf.aiHost}/api/`,
        "websocketUrl": `${webSocketUrl}`
      }],
    };
    //if (annotateState.sidebarAppId) {
    innerHtmlJson["sidebarAppId"] = 1;
    //}

    script.innerHTML = JSON.stringify(innerHtmlJson);
    if (addElement) {
      doc.body.appendChild(script);
    }
  }

  private scrollTo(
    id: string
  ) {
    const el = document.getElementById(id);
    if (el instanceof HTMLElement) {
      el.style.background = 'cornsilk';
      setTimeout(() => {
        el.style.background = '';
      }, 1000);

      scrollInParent(el, {topOffset: 100, behavior: 'smooth', left: null});
    }

  }
}

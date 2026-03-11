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
  combineLatest,
  distinctUntilChanged,
  skip,
  Subject,
  takeUntil,
} from 'rxjs';
import { DocumentService } from '@/shared/services/document.service';
import {LeosConfig, Permission} from "@/shared";
import {HttpClient} from "@angular/common/http";
import {DomSanitizer, SafeResourceUrl} from "@angular/platform-browser";
import {AppConfigService} from "@/core/services/app-config.service";
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-ai-annotations',
  templateUrl: './ai-annotations.component.html',
  styleUrls: ['./ai-annotations.component.scss'],
})
export class AiAnnotationsComponent
  implements OnDestroy, AfterViewInit, OnChanges
{
  @Input() documentId: string;
  @Input() connectedEntity?: string;
  @Input() containerId;
  @Input() permissions: Permission[] = [];
  @Input() proposalRef?: string;
  @Input() showGuideLinesButton = true;
  @Input() sidebarAppId?: string;
  @ViewChild('aiContainer', { static: true })
  iframeEl?: HTMLIFrameElement;

  private mutationObserver?: MutationObserver;
  private canvasMutationObserver?: MutationObserver;
  private canvasEl?: HTMLCanvasElement;
  private toggleBtnEl?: HTMLButtonElement;
  private conf: LeosConfig;

  url: SafeResourceUrl;

  private destroy$ = new Subject<void>();

  constructor(
    @Inject(DOCUMENT) private document: Document,
    private documentService: DocumentService,
    private appConfig: AppConfigService,
    protected http: HttpClient,
    protected domSanitizer: DomSanitizer,
    private translateService: TranslateService,
  ) {}

  ngAfterViewInit() {
    combineLatest([
      this.documentService.documentView$,
      this.documentService.reloadTrigger$,
    ])
      .pipe(
        takeUntil(this.destroy$),
        distinctUntilChanged(
          (a, b) => a.length === b.length && a.every((v, i) => v === b[i]),
        ),
        skip(1),
      )
      .subscribe(() => console.log("DOC"));
    this.appConfig.config.subscribe((conf) => {
      if (conf) {
        const lang = this.translateService.currentLang;
        this.url = this.domSanitizer.bypassSecurityTrustResourceUrl(conf.aiClientUrl + '?lang=' + lang);
        this.conf = conf;
      }
    });
    this.translateService.onLangChange.subscribe((value: LangChangeEvent) => {
      const lang = value.lang;
      this.url = this.domSanitizer.bypassSecurityTrustResourceUrl(this.conf.aiClientUrl + '?lang=' + lang);
    })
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
}

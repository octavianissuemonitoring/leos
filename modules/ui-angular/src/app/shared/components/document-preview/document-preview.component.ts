import { Component, output, viewChild, ChangeDetectionStrategy, ChangeDetectorRef, inject, OnInit, OnDestroy } from '@angular/core';
import { NgxExtendedPdfViewerModule } from 'ngx-extended-pdf-viewer';
import { DomSanitizer } from '@angular/platform-browser';
import { EuiGrowlService } from '@eui/core';

import { EuiDialogComponent, EuiDialogService, EuiDialogModule } from '@eui/components/eui-dialog';
import { EuiButtonModule } from '@eui/components/eui-button';
import { DocumentService } from '@/shared/services/document.service';
import { firstValueFrom, Subject, takeUntil } from 'rxjs';

@Component({
  selector: 'app-document-preview',
  templateUrl: './document-preview.component.html',
  imports: [NgxExtendedPdfViewerModule, EuiButtonModule, EuiDialogModule],
  providers: [
    EuiDialogService,
  ],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DocumentPreviewComponent implements OnInit, OnDestroy {
  filepathNeme: string | Blob = null;
  isLoading = false;
  loadingTimeMs: number = null;
  dialogTitle = 'Document Preview';

  readonly dialog = viewChild<EuiDialogComponent>('dialog');
  readonly dialogOpen = output<boolean>();

  private documentService = inject(DocumentService);
  private sanitizer = inject(DomSanitizer);
  private growlService = inject(EuiGrowlService);
  private destroy$ = new Subject<void>();

  constructor(private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    this.documentService.openPreviewDialog$
      .pipe(takeUntil(this.destroy$))
      .subscribe((shouldOpen) => {
        if (shouldOpen) {
          this.openDialog();
        }
      });
    
    this.documentService.previewReady$
      .pipe(takeUntil(this.destroy$))
      .subscribe((isReady) => {
        if (isReady) {
          this.documentService.previewLoadTime$
            .pipe(takeUntil(this.destroy$))
            .subscribe((loadTime) => {
              this.showPreviewReadyNotification(loadTime);
            });
        }
      });
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  public async openDialog(): Promise<void> {
    const cachedBlob = this.documentService.getCachedPreview();
    
    if (cachedBlob) {
      this.filepathNeme = cachedBlob;
      this.isLoading = false;
      this.dialogOpen.emit(true);
      this.dialog().openDialog();
      this.cdr.detectChanges();
    } else {
      this.dialogOpen.emit(true);
      this.dialog().openDialog();
      this.isLoading = true;
      this.loadingTimeMs = null;
      this.cdr.detectChanges();
      
      const startTime = Date.now();
      
      try {
        const response = await firstValueFrom(this.documentService.documentPreview(false));
        this.filepathNeme = response.body;
        this.loadingTimeMs = Date.now() - startTime;
        this.isLoading = false;
        this.cdr.detectChanges();
      } catch (error) {
        console.error('Error loading PDF preview:', error);
        this.isLoading = false;
        this.filepathNeme = null;
        this.loadingTimeMs = null;
        this.cdr.detectChanges();
      }
    }
  }
  
  private showPreviewReadyNotification(loadTimeMs: number) {
    const loadTimeSec = (loadTimeMs / 1000).toFixed(2);
    this.growlService.growl({
      severity: 'success',
      detail: `Document preview is ready (loaded in ${loadTimeSec} seconds)`,
      life: 3000,
    });
  }

  onClose() {
    this.dialogOpen.emit(false);
    this.filepathNeme = null;
    this.isLoading = false;
    this.loadingTimeMs = null;
  }

}

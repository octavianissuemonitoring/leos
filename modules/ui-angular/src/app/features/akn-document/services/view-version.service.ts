import { DocumentViewResponse } from '@/shared/models/document-view-response.model';
import { DocumentService } from '@/shared/services/document.service';
import { Injectable } from '@angular/core';
import {
  BehaviorSubject,
  Observable,
  Subject,
  combineLatestWith,
  mergeMap,
  skip,
  take,
  takeUntil,
} from 'rxjs';
import { SyncDocumentScrollService } from './sync-document-scroll.service';

@Injectable({
  providedIn: 'root',
})
export class ViewVersionService {
  versionView$: Observable<DocumentViewResponse | null>;
  cleanVersionView$: Observable<DocumentViewResponse | null>;
  viewModeEnabled$: Observable<boolean>;

  versionId$: Observable<string | null>;
  isVersionViewActive$: Observable<boolean>;

  private viewModeEnabledBS = new BehaviorSubject<boolean>(null);
  private isVersionViewActiveBS = new BehaviorSubject<boolean>(false);
  private versionIdBS = new BehaviorSubject<string | null>(null);
  private cleanVersionViewBS = new BehaviorSubject<DocumentViewResponse | null>(
    null,
  );
  private destroy$ = new Subject<void>();

  constructor(
    protected documentService: DocumentService,
    protected syncScrollService: SyncDocumentScrollService,
  ) {
    this.versionId$ = this.versionIdBS.asObservable();
    this.isVersionViewActive$ = this.isVersionViewActiveBS.asObservable();
    this.cleanVersionView$ = this.cleanVersionViewBS.asObservable();
    this.viewModeEnabled$ = this.viewModeEnabledBS.asObservable();

    this.versionView$ = this.versionId$.pipe(
      takeUntil(this.destroy$),
      skip(1),
      combineLatestWith(this.documentService.documentRefAndCategory$),
      mergeMap(([versionId, option]) =>
        this.documentService.getDocumentVersion(option.category, versionId),
      ),
    );

    this.viewModeEnabled$.subscribe((versionViewd) =>
      this.isVersionViewActiveBS.next(versionViewd),
    );
  }

  closeVersionView(setPage = true) {
    console.log('pressed to close');
    this.documentService.resetZoomValues();
    this.pressedViewMode(false);
    //if (setMode) this.documentService.setPageMode(PageMode.Normal);
  }

  showCleanVersion() {
    this.cleanVersionView$.pipe(take(1)).subscribe(() => {
      this.documentService.showCleanVersion();
    });
  }

  toggleSyncScroll() {
    const current = this.syncScrollService.isSyncScrollEnabled;
    this.syncScrollService.setSyncScroll(!current);
  }

  setVersionView(versionNumber: string) {
    this.versionIdBS.next(versionNumber);

    this.viewModeEnabled$.pipe(take(1)).subscribe((versionCompared) => {
      if (!versionCompared) this.pressedViewMode();
    });
  }

  pressedViewMode(enabled?: boolean) {
    if (this.viewModeEnabledBS.value !== enabled)
      this.toggleSubject(this.viewModeEnabledBS, enabled);
  }

  public toggleSubject(subj: Subject<boolean>, value?: boolean) {
    subj.pipe(take(1)).subscribe((oldVal) => {
      const nextVal = value ?? !oldVal;
      subj.next(nextVal);
    });
  }
}

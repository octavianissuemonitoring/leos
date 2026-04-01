import { Component, inject, ChangeDetectorRef, OnDestroy, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Classification } from "../../../../../../../../shared/models/classifications.models";
import { ApiService } from "@shared/services/api.service";
import {ClassificationComponent} from "../classification/classification.component";
import { EuiAppShellService } from "@eui/core";
import {StoreService} from "@shared/services/store.service";
import {AIBridgeService} from "@shared/services/ai-bridge";
import { Subscription, BehaviorSubject, Observable, combineLatest, takeUntil, Subject } from 'rxjs';
import {EventsService} from "@shared/services/events.service";
import { ScrollingModule } from '@angular/cdk/scrolling';
import {DocInfo} from "@shared/models/document.model";
import {HtmlUtil} from "@shared/util/html-util";

@Component({
    selector: 'app-classifications-list',
    templateUrl: './classifications-list.component.html',
    styleUrls: ['./classifications-list.component.scss'],
    imports: [
        ScrollingModule,
        CommonModule,
        ClassificationComponent
    ]
})
export class ClassificationsListComponent implements OnDestroy {
    classifications: Classification[];
    private linkedClassifications: Classification[];
    private destroy$ = new Subject<void>();
    private visibleClassificationsBS = new BehaviorSubject<Classification[]>(null);
    visibleClassification$: Observable<Classification[]>;
    mapClassificationHTML: Map<number, ElementRef>;
    categories: string[];

    apiService = inject(ApiService);
    changes = inject(ChangeDetectorRef);
    store = inject(StoreService);
    private bridge = inject(AIBridgeService);
    protected loadingService = inject(EuiAppShellService);
    events = inject(EventsService);
    private classificationsSubscription: Subscription;
    private selectSubscription: Subscription;
    private hoverSubscription: Subscription;
    private changeSubscription: Subscription;
    private readySubscription: Subscription;
    private categoriesSubscription: Subscription;
    private docInfoSubs: Subscription;

    docInfo: DocInfo;
    isAscending = true;

    htmlUtil = new HtmlUtil();

    constructor() {
        this.visibleClassification$ = this.visibleClassificationsBS.asObservable();
        this.mapClassificationHTML = new Map();
        this.classificationsSubscription = combineLatest([this.apiService.classifications$, this.bridge.docInfo$])
            .pipe(takeUntil(this.destroy$))
            .subscribe(([classifications, docInfo]) => {
                if (!this.apiService.isLoading) {
                    this.loadingService.isBlockDocumentActive = false;
                }
                this.docInfo = docInfo;
                if (classifications) {
                    this.classifications = classifications;
                    this.initMap();
                    const classificationsWithCategory = this.classifications.filter((c) => c.category && c.category.length>0);
                    const sortedClassifications = classificationsWithCategory
                        .map((c) => this.htmlUtil.extractEltInfoById(this.docInfo, c))
                        .sort((a, b) => (this.isAscending ? a.order - b.order : b.order - a.order));
                    ;
                    this.visibleClassificationsBS.next(sortedClassifications);
                    this.updateLinkedClassifications();
                    this.bridge.sendMessage({type: 'classifications', data: this.linkedClassifications});
                    this.changes.detectChanges();
                }
            });
        this.selectSubscription = this.events.selectEvent$.subscribe((c : Classification) => {
            if (c) {
                this.setCoordinatesAndSendSelect(c.selected ? c : null);
            }
        });
        this.hoverSubscription = this.events.hoverEvent$.subscribe((c : Classification) => {
            if (c) {
                this.setCoordinatesAndSendSelect(c.selected ? c : null);
            }
        });
        this.changeSubscription = this.events.changeEvent$.subscribe((c : Classification) => {
            if (c) {
                setTimeout(function(){ this.setCoordinatesAndSendSelect(null) }.bind(this), 500);
            }
        });
        this.readySubscription = this.store.config$.subscribe((ready) => {
            if (ready) {
                this.apiService.getClassifications(this.store.getDocumentHref() as string);
            }
        })
        this.categoriesSubscription = this.apiService.categories$.subscribe((categories) => {
            if (categories) {
                this.categories = categories;
            }
        });
        this.apiService.getCategories();
        this.bridge.requestDocInfo();
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
        if (this.classificationsSubscription) {
            this.classificationsSubscription.unsubscribe();
        }
        if (this.selectSubscription) {
            this.selectSubscription.unsubscribe();
        }
        if (this.hoverSubscription) {
            this.hoverSubscription.unsubscribe();
        }
        if (this.readySubscription) {
            this.readySubscription.unsubscribe();
        }
        if (this.categoriesSubscription) {
            this.categoriesSubscription.unsubscribe();
        }
        if (this.visibleClassificationsBS) {
            this.visibleClassificationsBS.unsubscribe();
        }
        if (this.docInfoSubs) {
            this.docInfoSubs.unsubscribe();
        }
        if (this.changeSubscription) {
            this.changeSubscription.unsubscribe();
        }
    }

    getIndex(classification: Classification) {
        return this.classifications.indexOf(classification) + 1;
    }

    getClassificationsCoordinates() {
        for (const classification of this.linkedClassifications) {
            classification.coordinates = this.mapClassificationHTML.get(classification.id).nativeElement.getBoundingClientRect();
        }
        return this.linkedClassifications;
    }

    updateLinkedClassifications() {
        this.linkedClassifications = this.visibleClassificationsBS.value.filter((c) => c.selected || c.hover);
        for (const classification of this.linkedClassifications) {
            classification.coordinates = this.mapClassificationHTML.get(classification.id).nativeElement.getBoundingClientRect();
        }
    }

    private setCoordinatesAndSendSelect(c: Classification) {
        this.updateLinkedClassifications();
        this.bridge.sendMessage({type: 'select', data: {classification: c, classifications: this.linkedClassifications}});
    }

    private initMap() {
        for (const classification of this.classifications) {
            this.mapClassificationHTML.clear();
            this.mapClassificationHTML.set(classification.id, null);
        }
    }

    scrollClassifications() {
        this.bridge.sendMessage({type: 'scroll', data: true});
    }

    scrollEndClassifications() {
        this.bridge.sendMessage({type: 'classifications', data: this.getClassificationsCoordinates()});
    }
}

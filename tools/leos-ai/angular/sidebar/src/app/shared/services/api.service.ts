import { Injectable, inject, OnDestroy } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Classification } from "../../../../../shared/models/classifications.models";
import {
    BehaviorSubject,
    Observable,
    Subscription,
    Subject,
    take,
    takeUntil,
} from 'rxjs';
import {AIBridgeService} from "@shared/services/ai-bridge";
import {DocInfo} from "@shared/models/document.model";

@Injectable({providedIn: 'root'})
export class ApiService implements OnDestroy {
    private http = inject(HttpClient);
    private bridge = inject(AIBridgeService);
    private apiBaseUrl: string;
    public classifications$: Observable<Classification[]>;
    private classificationBS = new BehaviorSubject<Classification[]>(null);
    public categories$: Observable<string[]>;
    private categoriesBS = new BehaviorSubject<string[]>(null);
    private startClassificationSubs: Subscription;
    private destroy$ = new Subject<void>();
    public isLoading = false;

    constructor() {
        this.apiBaseUrl = document.baseURI.replace(/[^/]+\/$/, 'api');
        this.classifications$ = this.classificationBS.asObservable();
        this.categories$ = this.categoriesBS.asObservable();
    }

    ngOnDestroy(): void {
        if (this.startClassificationSubs) {
            this.startClassificationSubs.unsubscribe();
        }
        this.destroy$.next();
        this.destroy$.complete();
    }

    getClassifications(billRef: string) {
        if (!billRef) {
            return;
        }
        this.http
            .get<Classification[]>(
                `${this.apiBaseUrl}/getClassifications/${billRef}`,
                {},
            )
            .subscribe({
                next: (val) => {
                    this.isLoading = false;
                    this.classificationBS.next(val);
                },
                error: (err) => {
                    this.isLoading = false;
                    this.classificationBS.next([]);
                    console.log(err);
                }
            });
    }

    startClassifications(documentRef: string) {
        this.isLoading = true;
        if (!documentRef) {
            return;
        }
        this.startClassificationSubs = this.bridge.docInfo$.pipe(
            takeUntil(this.destroy$),
            take(1),
        ).subscribe((data: DocInfo) => {
            const headerDict = {
                'Content-Type': 'text/plain',
            }
            const requestOptions = {
                headers: new HttpHeaders(headerDict),
            };
            this.http
                .put(
                    `${this.apiBaseUrl}/startClassification/${documentRef}`,
                    data.xml,
                    requestOptions
                )
                .subscribe({
                    next: () => {
                        setTimeout(function(){ this.getClassifications(documentRef) }.bind(this), 5000);
                    },
                    error: (err) => {
                        console.error(err);
                        this.isLoading = false;
                    }
                });
        });
        this.bridge.requestDocInfo();
    }

    getCategories() {
        this.http
            .get<string[]>(
                `${this.apiBaseUrl}/categories`,
                {},
            )
            .subscribe({
                next: (val) => {
                    this.categoriesBS.next(val);
                },
                error: (err) => {
                    console.log(err);
                }
            });
    }
}

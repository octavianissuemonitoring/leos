import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import {Classification} from "@shared/models/classifications.models";
import {
    BehaviorSubject,
    Observable,
} from 'rxjs';
import {StoreService} from "@shared/services/store.service";

@Injectable({providedIn: 'root'})
export class ApiService {
    private http = inject(HttpClient);
    private apiBaseUrl: string;
    public classifications$: Observable<Classification[]>;
    private classificationBS = new BehaviorSubject<Classification[]>(null);
    public categories$: Observable<string[]>;
    private categoriesBS = new BehaviorSubject<string[]>(null);

    constructor() {
        this.apiBaseUrl = document.baseURI.replace(/[^/]+\/$/, 'api');
        this.classifications$ = this.classificationBS.asObservable();
        this.categories$ = this.categoriesBS.asObservable();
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
                    this.classificationBS.next(val);

                },
                error: (err) => {
                    this.classificationBS.next([]);
                    console.log(err);
                }
            });
    }

    startClassifications(store: StoreService) {
        if (!store.getDocumentHref()) {
            return;
        }
        if (!store.getDocument() || !store.getDocument().xml) {
            return;
        }
        const headerDict = {
            'Content-Type': 'text/plain',
        }
        const requestOptions = {
            headers: new HttpHeaders(headerDict),
        };
        this.http
            .put(
                `${this.apiBaseUrl}/startClassification/${store.getDocumentHref()}`,
                store.getDocument().xml,
                requestOptions
            )
            .subscribe({
                next: () => {
                    setTimeout(function(){ this.getClassifications(store.getDocumentHref()) }.bind(this), 5000);
                },
                error: (err) => {
                    console.error(err);
                }
            });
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

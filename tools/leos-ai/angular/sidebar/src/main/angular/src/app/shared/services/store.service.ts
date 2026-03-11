import { Injectable } from '@angular/core';
import { Classification } from "@shared/models/classifications.models";
import { DocInfo } from "@shared/models/document.model";
import { ILeosAIJsonConfig } from "../../../../../../../../shared/models/config.model";
import {
    BehaviorSubject,
    Observable,
} from 'rxjs';

@Injectable({providedIn: 'root'})
export class StoreService {
    private documentHrefKey = "documentHref";
    private userKey = "user";
    private classificationsKey = "classifications";
    private configKey = "config";
    private documentKey = "document";
    public config$: Observable<boolean>;
    private configBS = new BehaviorSubject<boolean>(false);

    constructor() {
        this.config$ = this.configBS.asObservable();
    }


    setItem(key: string, value): void {
        try {
            const jsonValue = JSON.stringify(value);
            localStorage.setItem(key, jsonValue);
        } catch (error) {
            console.error('Error saving to local storage', error);
        }
    }

    getItem<T>(key: string): T | null {
        try {
            const value = localStorage.getItem(key);
            return value ? JSON.parse(value) : null;
        } catch (error) {
            console.error('Error reading from local storage', error);
            return null;
        }
    }

    removeItem(key: string): void {
        localStorage.removeItem(key);
    }

    clear(): void {
        localStorage.clear();
    }

    setClassifications(classifications: Classification[]) {
        this.setItem(this.classificationsKey, classifications);
    }

    getClassfications() {
        this.getItem(this.classificationsKey);
    }

    setDocumentHref(documentHref: string) {
        this.setItem(this.documentHrefKey, documentHref);
    }

    getDocumentHref() {
        return this.getItem(this.documentHrefKey);
    }

    setUser(userLogin: string) {
        this.setItem(this.userKey, userLogin);
    }

    getUser() {
        return this.getItem(this.userKey);
    }

    setConfig(conf: ILeosAIJsonConfig) {
        this.setDocumentHref(conf.uri)
        this.setItem(this.configKey, conf);
        if (conf) {
            this.configBS.next(true);
        }
    }

    getConfig(): ILeosAIJsonConfig {
        return this.getItem(this.configKey);
    }

    setDocument(doc: DocInfo) {
        this.setItem(this.documentKey, doc);
    }

    getDocument(): DocInfo {
        return this.getItem(this.documentKey) as DocInfo;
    }
}

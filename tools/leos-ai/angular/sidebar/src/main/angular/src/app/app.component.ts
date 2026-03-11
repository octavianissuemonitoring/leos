import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { EUI_BUTTON } from "@eui/components/eui-button";
import { EUI_LANGUAGE_SELECTOR } from '@eui/components/eui-language-selector';
import { EUI_USER_PROFILE } from '@eui/components/eui-user-profile';
import { EUI_ICON } from '@eui/components/eui-icon';
import { EUI_LAYOUT } from '@eui/components/layout';
import { EUI_PAGE } from '@eui/components/eui-page';
import { Subject } from 'rxjs';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ActivatedRoute } from '@angular/router';
import {AIBridgeService} from "@shared/services/ai-bridge";
import { Subscription } from 'rxjs';
import {StoreService} from "@shared/services/store.service";
import {DocInfo} from "@shared/models/document.model";

@Component({
    selector: 'app-root',
    templateUrl: './app.component.html',
    imports: [
        TranslateModule,
        ...EUI_LAYOUT,
        ...EUI_ICON,
        ...EUI_USER_PROFILE,
        ...EUI_LANGUAGE_SELECTOR,
        ...EUI_PAGE,
        ...EUI_BUTTON,
    ],
})
export class AppComponent implements OnInit, OnDestroy {
    private destroy$ = new Subject<void>();

    translateService = inject(TranslateService);
    private route = inject(ActivatedRoute);
    private bridge = inject(AIBridgeService);
    private store = inject(StoreService);
    private messageSubscription!: Subscription;

    constructor() {
        this.translateService.use('en');
    }

    ngOnInit(): void {
        this.route.queryParams.subscribe( params => {
           const lang = params['lang'];
           if (lang) {
               this.translateService.use(lang);
           }
        });
        if (window.location.ancestorOrigins && window.location.ancestorOrigins.length > 0) {
            this.messageSubscription = this.bridge.listenForMessages(window.location.ancestorOrigins[0])
                .subscribe(message => {
                    console.log('Received message from parent:', message);
                    if (message.type === 'config') {
                        this.store.setConfig(message.data);
                    }
                    if (message.type === 'responseDocument') {
                        this.store.setDocument(message.data as DocInfo);
                    }
                });
            this.bridge.sendMessageToParent({type: 'getConfig', data: ''}, window.location.ancestorOrigins[0]);
            this.bridge.sendMessageToParent({type: 'requestDocument', data: ''}, window.location.ancestorOrigins[0]);
        }
     }

    ngOnDestroy() {
        this.destroy$.next();
        this.destroy$.complete();
        if (this.messageSubscription) {
            this.messageSubscription.unsubscribe();
        }
    }
}

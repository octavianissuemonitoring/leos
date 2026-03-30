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
        this.bridge.requestConfig();
     }

    ngOnDestroy() {
        this.destroy$.next();
        this.destroy$.complete();
    }
}

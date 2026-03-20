import { Component, inject } from '@angular/core';
import { CONFIG_TOKEN, EuiAppConfig, EuiAppShellService } from '@eui/core';
import { EUI_PAGE } from '@eui/components/eui-page';
import { EUI_BUTTON } from '@eui/components/eui-button';
import { EUI_LANGUAGE_SELECTOR } from '@eui/components/eui-language-selector';
import { EUI_USER_PROFILE } from '@eui/components/eui-user-profile';
import { EUI_ICON } from '@eui/components/eui-icon';
import { EUI_LAYOUT } from '@eui/components/layout';
import { TranslateModule } from '@ngx-translate/core';
import {ClassificationsListComponent} from "./classifications/components/classifications-list/classifications-list.component";
import {ApiService} from "@shared/services/api.service";
import {ClassificationsStatisticsComponent} from "./classifications/components/classifications-statistics/classifications-statistics.component";
import {StoreService} from "@shared/services/store.service";

@Component({
    templateUrl: './classifier.component.html',
    imports: [
        TranslateModule,
        ...EUI_LAYOUT,
        ...EUI_ICON,
        ...EUI_USER_PROFILE,
        ...EUI_LANGUAGE_SELECTOR,
        ...EUI_PAGE,
        ...EUI_BUTTON,
        ClassificationsListComponent,
        ClassificationsStatisticsComponent
    ],
})
export class ClassifierComponent {
    protected config: EuiAppConfig = inject(CONFIG_TOKEN);
    protected apiService = inject(ApiService);
    protected loadingService = inject(EuiAppShellService);
    store = inject(StoreService);

    constructor() {
        console.log(this.config);
    }

    startClassification() {
        console.log("start classification");
        this.loadingService.isBlockDocumentActive = true;
        this.apiService.startClassifications(this.store.getDocumentHref() as string);
    }
}

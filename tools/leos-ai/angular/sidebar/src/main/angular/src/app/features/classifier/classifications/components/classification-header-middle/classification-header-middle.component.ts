import { Component, Input, inject, OnDestroy } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import {TimestampComponent} from "../timestamp/timestamp.component";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';
import { HtmlUtil } from '@shared/util/html-util';
import {StoreService} from "@shared/services/store.service";
import {DocInfo} from "@shared/models/document.model";
import {AIBridgeService} from "@shared/services/ai-bridge";
import {
    Subscription,
} from 'rxjs';

@Component({
    selector: 'app-classification-header-middle',
    templateUrl: './classification-header-middle.component.html',
    styleUrls: ['./classification-header-middle.component.scss'],
    imports: [
        TimestampComponent,
        TranslateModule,
        ...EUI_CARD,
    ]
})
export class ClassificationHeaderMiddleComponent implements OnDestroy {
    translate = inject(TranslateService);
    store = inject(StoreService);
    bridge = inject(AIBridgeService);
    docInfoSubs: Subscription;

    @Input()
    docInfo: DocInfo;
    @Input()
    classification: Classification;
    @Input()
    index: number;

    htmlUtil = new HtmlUtil();

    classificationRef() {
        return this.htmlUtil.extractEltInfoById(this.docInfo, this.classification.legal_provision_eId);
    }

    ngOnDestroy(): void {
        if (this.docInfoSubs) {
            this.docInfoSubs.unsubscribe();
        }
    }
}

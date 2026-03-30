import { Component, Input, inject } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import {TimestampComponent} from "../timestamp/timestamp.component";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';
import {StoreService} from "@shared/services/store.service";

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
export class ClassificationHeaderMiddleComponent {
    translate = inject(TranslateService);
    store = inject(StoreService);

    @Input()
    classification: Classification;
    @Input()
    index: number;

    classificationRef() {
        return this.classification.label;
    }
}

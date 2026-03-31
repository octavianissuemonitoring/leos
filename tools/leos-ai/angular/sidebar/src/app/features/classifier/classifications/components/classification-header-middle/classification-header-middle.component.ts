import { Component, Input, inject } from '@angular/core';
import { Classification } from "../../../../../../../../shared/models/classifications.models";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';
import {StoreService} from "@shared/services/store.service";
import { EUI_CHIP_LIST } from '@eui/components/eui-chip-list';
import { EUI_CHIP } from '@eui/components/eui-chip';


@Component({
    selector: 'app-classification-header-middle',
    templateUrl: './classification-header-middle.component.html',
    styleUrls: ['./classification-header-middle.component.scss'],
    imports: [
        TranslateModule,
        ...EUI_CARD,
        ...EUI_CHIP_LIST,
        ...EUI_CHIP,
    ]
})
export class ClassificationHeaderMiddleComponent {
    translate = inject(TranslateService);
    store = inject(StoreService);

    @Input()
    classification: Classification;
    @Input()
    selectedCategories: string[];
    @Input()
    isCollapsed: boolean;
    @Input()
    index: number;

    classificationRef() {
        return this.classification.label;
    }
}

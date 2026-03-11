import { Component, Input, inject } from '@angular/core';
import { Classification } from "@shared/models/classifications.models";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';

@Component({
    selector: 'app-classification-header-left',
    templateUrl: './classification-header-left.component.html',
    styleUrls: ['./classification-header-left.component.scss'],
    imports: [
        TranslateModule,
        ...EUI_CARD,
    ]
})
export class ClassificationHeaderLeftComponent {
    isClassificationSelected = false;

    translate = inject(TranslateService);

    @Input()
    classification: Classification;
    @Input()
    index: number;

    selectClassification() {
        this.isClassificationSelected = !this.isClassificationSelected;
        this.classification.selected = this.isClassificationSelected
    }
}

import { Component, Input, inject, Output, EventEmitter } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';
import {EventsService} from "@shared/services/events.service";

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
    events = inject(EventsService);

    @Input()
    classification: Classification;
    @Input()
    index: number;
    @Output()
    public selectCard: EventEmitter<void>;

    constructor() {
        this.selectCard = new EventEmitter();
    }

    selectClassification() {
        this.isClassificationSelected = !this.isClassificationSelected;
        this.classification.selected = this.isClassificationSelected;
        this.selectCard.emit();
    }
}

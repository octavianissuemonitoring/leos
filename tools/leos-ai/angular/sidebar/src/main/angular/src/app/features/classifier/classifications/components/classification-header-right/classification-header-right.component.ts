import { Component, Input, Output, inject, EventEmitter } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import {SaveClassificationBtnComponent} from "../save-classification-btn/save-classification-btn.component";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_CARD } from '@eui/components/eui-card';

@Component({
    selector: 'app-classification-header-right',
    templateUrl: './classification-header-right.component.html',
    styleUrls: ['./classification-header-right.component.scss'],
    imports: [
        SaveClassificationBtnComponent,
        TranslateModule,
        ...EUI_CARD
    ]
})
export class ClassificationHeaderRightComponent {
    translate = inject(TranslateService);

    @Input()
    classification: Classification;
    @Input()
    index: number;
    @Output()
    public saving: EventEmitter<void>;
    @Output()
    public editing: EventEmitter<void>;

    isSaving = false;

    constructor() {
        this.saving = new EventEmitter();
        this.editing = new EventEmitter();
    }

    save() {
        this.saving.emit();
        this.isSaving = true;
    }

    edit() {
        this.editing.emit();
    }
}

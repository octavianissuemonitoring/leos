'use strict';

import { Component,
    Output,
    EventEmitter,
} from '@angular/core';
import { EUI_BUTTON } from '@eui/components/eui-button';
import { EUI_ICON } from '@eui/components/eui-icon';
import { EUI_DROPDOWN } from '@eui/components/eui-dropdown';
import { TranslateModule } from '@ngx-translate/core';

@Component({
    selector: 'app-save-classification-btn',
    templateUrl: 'save-classification-btn.component.html',
    styleUrls: ['./save-classification-btn.component.scss'],
    imports: [
        TranslateModule,
        EUI_BUTTON,
        EUI_DROPDOWN,
        EUI_ICON
    ]
})
export class SaveClassificationBtnComponent {
    @Output()
    public save: EventEmitter<void>;
    @Output()
    public edit: EventEmitter<void>;


    constructor() {
        this.save = new EventEmitter();
        this.edit = new EventEmitter();
    }

    onSaveClick(event: Event) {
        event.stopPropagation();
        this.save.emit();
    }

    onEditClick() {
        this.edit.emit();
    }

    public dropdownClick(event: Event): void {
        event.stopPropagation();
    }

}

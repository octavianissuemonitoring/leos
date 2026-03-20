import { Component, OnInit, Input, model, inject, ViewChild } from '@angular/core';
import { Classification } from "@shared/models/classifications.models";
import { ClassificationHeaderRightComponent } from "../classification-header-right/classification-header-right.component";
import { ClassificationHeaderLeftComponent } from "../classification-header-left/classification-header-left.component";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_ICON } from '@eui/components/eui-icon';
import { EUI_CHIP_LIST } from '@eui/components/eui-chip-list';
import { EUI_CHIP } from '@eui/components/eui-chip';
import { EUI_CARD, EuiCardComponent } from '@eui/components/eui-card';
import {EUI_AUTOCOMPLETE, EuiAutoCompleteItem, EuiAutocompleteComponent} from '@eui/components/eui-autocomplete';
import {ClassificationHeaderMiddleComponent} from "../classification-header-middle/classification-header-middle.component";

@Component({
    selector: 'app-classification',
    templateUrl: './classification.component.html',
    styleUrls: ['./classification.component.scss'],
    imports: [
        ClassificationHeaderRightComponent,
        ClassificationHeaderLeftComponent,
        ClassificationHeaderMiddleComponent,
        TranslateModule,
        ...EUI_ICON,
        ...EUI_CHIP_LIST,
        ...EUI_CHIP,
        ...EUI_AUTOCOMPLETE,
        ...EUI_CARD,
    ]
})
export class ClassificationComponent implements OnInit {
    @Input()
    classification!: Classification;
    @Input()
    index: number;
    @Input()
    categories!: string[];
    @ViewChild("card")
    card: EuiCardComponent;

    translate = inject(TranslateService);

    currentCategory = model('');
    selectedCategories: string[];
    autocompleteData: EuiAutoCompleteItem[] = [];
    isSaving = false;
    isEdit = false;

    @ViewChild('autoComplete')
    autoCompleteElt?: EuiAutocompleteComponent;

    ngOnInit(): void {
        this.selectedCategories = this.classification.category;
        for (const category of this.categories) {
            this.autocompleteData.push({"id": category, "label": this.translate.instant(category)});
        }
    }

    remove(value: string): void {
        const index = this.selectedCategories.indexOf(value);
        if (index > -1) {
            this.selectedCategories.splice(index, 1);
        }
    }

    selected(items: EuiAutoCompleteItem[]): void {
        this.selectedCategories.push(items[0].id as string);
        this.autoCompleteElt.autocompleteDataSelected = null;
        this.autoCompleteElt.autocompleteControl.setValue('');
    }

    getAutocompleteData() {
        return this.autocompleteData.filter((d) => !this.selectedCategories.includes(d.id as string))
    }

    save() {
        this.isSaving = true;
        this.isEdit = false;
    }

    edit() {
        this.isEdit = true;
        this.card.euiCollapsed = false;
    }
}

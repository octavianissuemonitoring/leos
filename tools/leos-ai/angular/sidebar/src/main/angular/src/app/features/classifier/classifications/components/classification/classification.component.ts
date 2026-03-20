import { Component, OnInit, Input, inject, ViewChild, ElementRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import { ClassificationHeaderRightComponent } from "../classification-header-right/classification-header-right.component";
import { ClassificationHeaderLeftComponent } from "../classification-header-left/classification-header-left.component";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { EUI_ICON } from '@eui/components/eui-icon';
import { EUI_CHIP_LIST } from '@eui/components/eui-chip-list';
import { EUI_CHIP } from '@eui/components/eui-chip';
import { EUI_CARD, EuiCardComponent } from '@eui/components/eui-card';
import { EUI_BUTTON } from '@eui/components/eui-button';
import {ClassificationHeaderMiddleComponent} from "../classification-header-middle/classification-header-middle.component";
import {EventsService} from "@shared/services/events.service";
import {DocInfo} from "@shared/models/document.model";

export interface CategoryItem {
    id: string;
    label: string;
}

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
        ...EUI_BUTTON,
        ...EUI_CARD,
    ]
})
export class ClassificationComponent implements OnInit, AfterViewInit {
    @Input()
    classification!: Classification;
    @Input()
    index: number;
    @Input()
    categories!: string[];
    @Input()
    map: Map<number, ElementRef>;
    @Input()
    docInfo: DocInfo;
    @ViewChild("card")
    card: EuiCardComponent;
    @ViewChild("content")
    htmlCard: ElementRef<HTMLDivElement>;

    translate = inject(TranslateService);
    events = inject(EventsService);
    changes = inject(ChangeDetectorRef);

    selectedCategories: string[];

    categoriesData: CategoryItem[] = [];
    isSaving = false;
    isEdit = false;
    isCollapsed: boolean;

    ngOnInit(): void {
        this.selectedCategories = this.classification.category;
        for (const category of this.categories) {
            this.categoriesData.push({"id": category, "label": this.translate.instant(category)});
        }
        this.isCollapsed = true;
    }

    ngAfterViewInit(): void {
        this.map.set(this.classification.id, this.htmlCard);
    }

    remove(value: string): void {
        const index = this.selectedCategories.indexOf(value);
        if (index > -1) {
            this.selectedCategories.splice(index, 1);
        }
    }

    selected(event: CategoryItem): void {
        this.selectedCategories.push(event.id as string);
    }

    getAutocompleteData(): CategoryItem[] {
        return this.categoriesData.filter((d) => !this.selectedCategories.includes(d.id as string))
    }

    save() {
        this.isSaving = true;
        this.isEdit = false;
    }

    edit() {
        this.isEdit = true;
        this.isCollapsed = false;
        this.changes.detectChanges();
        this.events.changeSize(this.classification);

    }

    select() {
        this.events.select(this.classification);
    }

    onCollapse(event) {
        this.isCollapsed = event as boolean;
        this.events.changeSize(this.classification);
    }

    onMouseOut() {
        this.classification.hover = false;
        this.events.hover(this.classification);
    }

    onMouseOver(event) {
        event.stopPropagation();
        this.classification.hover = true;
        this.events.hover(this.classification);
    }
}

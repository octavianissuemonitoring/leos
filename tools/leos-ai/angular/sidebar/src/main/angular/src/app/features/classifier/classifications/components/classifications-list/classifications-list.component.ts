import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { Classification } from "@shared/models/classifications.models";
import { ApiService } from "@shared/services/api.service";
import {ClassificationComponent} from "../classification/classification.component";
import { EuiAppShellService } from "@eui/core";
import {StoreService} from "@shared/services/store.service";

@Component({
    selector: 'app-classifications-list',
    templateUrl: './classifications-list.component.html',
    styleUrls: ['./classifications-list.component.scss'],
    imports: [
        ClassificationComponent
    ]
})
export class ClassificationsListComponent {
    classifications: Classification[];
    visibleClassifications: Classification[];
    categories: string[];

    apiService = inject(ApiService);
    changes = inject(ChangeDetectorRef);
    store = inject(StoreService);
    protected loadingService = inject(EuiAppShellService);

    constructor() {
        this.apiService.classifications$.subscribe((classifications) => {
            this.loadingService.isBlockDocumentActive = false;
            if (classifications) {
                this.classifications = classifications;
                this.visibleClassifications = this.classifications.filter((c) => c.category && c.category.length>0);
                this.changes.detectChanges();
            }
        });
        this.store.config$.subscribe((ready) => {
            if (ready) {
                this.apiService.getClassifications(this.store.getDocumentHref() as string);
            }
        })
        this.apiService.categories$.subscribe((categories) => {
            if (categories) {
                this.categories = categories;
            }
        });
        this.apiService.getCategories();
    }

    getIndex(classification: Classification) {
        return this.classifications.indexOf(classification) + 1;
    }
}

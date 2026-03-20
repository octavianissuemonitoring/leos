import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { Classification } from "../../../../../../../../../../../shared/models/classifications.models";
import {EUI_PROGRESS_BAR} from '@eui/components/eui-progress-bar';
import {EUI_FEEDBACK_MESSAGE} from '@eui/components/eui-feedback-message';
import {EUI_ICON} from '@eui/components/eui-icon';
import {ApiService} from "@shared/services/api.service";
import { TranslateModule } from '@ngx-translate/core';

@Component({
    selector: 'app-classifications-statistics',
    templateUrl: './classifications-statistics.component.html',
    styleUrls: ['./classifications-statistics.component.scss'],
    imports: [
        TranslateModule,
        ...EUI_PROGRESS_BAR,
        ...EUI_FEEDBACK_MESSAGE,
        ...EUI_ICON
    ]
})
export class ClassificationsStatisticsComponent {
    classifications: Classification[];
    valClassificationsList: Classification[];
    claClassificationsList: Classification[];

    apiService = inject(ApiService);
    changes = inject(ChangeDetectorRef);

    constructor() {
        this.apiService.classifications$.subscribe((classifications) => {
            if (classifications) {
                this.classifications = classifications;
                this.valClassificationsList = this.classifications.filter((c) => c.validated);
                this.claClassificationsList = this.classifications.filter((c) => c.category && c.category.length > 0);
                this.changes.detectChanges();
            }
        });
    }

    validatedClassifications(): number {
        if (this.classifications && this.valClassificationsList) {
            return this.valClassificationsList.length/this.classifications.length*100;
        } else {
            return 0;
        }
    }

    validatedClassificationsText(): string {
        if (this.classifications && this.valClassificationsList) {
            return this.valClassificationsList.length + '/' + this.classifications.length
        } else {
            return '0/0';
        }
    }

    claClassifications(): number {
        if (this.classifications && this.claClassificationsList) {
            return this.claClassificationsList.length/this.classifications.length*100;
        } else {
            return 0;
        }
    }

    claClassificationsText(): string {
        if (this.classifications && this.claClassificationsList) {
            return this.claClassificationsList.length + '/' + this.classifications.length
        } else {
            return '0/0';
        }
    }
}

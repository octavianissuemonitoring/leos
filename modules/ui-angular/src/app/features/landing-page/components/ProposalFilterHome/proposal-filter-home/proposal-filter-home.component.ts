import { LandingPageComponent } from '@/features/landing-page/containers/landing-page/landing-page.component';
import {
  DEFAULT_LIMIT,
  DEFAULT_PAGE,
  DEFAULT_SEARCH,
  DEFAULT_SORT_ORDER,
  FilterOption,
  ProposalFilter,
  ProposalFilterGroup,
} from '@/features/proposals/models';
import { Store } from '@ngrx/store';
import { ProposalService } from '@/features/proposals/services/proposal.service';
import { CatalogItem, ProcedureType, Role } from '@/shared';
import {
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
} from '@angular/core';
import { FormBuilder, FormControl, FormGroup } from '@angular/forms';
import { ParamMap, Params, Router } from '@angular/router';
import { getI18nState } from '@eui/base';
import { TranslateService } from '@ngx-translate/core';
import {
  takeUntil,
  combineLatest,
  take,
  skip,
  Subject,
  Subscription,
  debounceTime,
} from 'rxjs';
type ProposalsState = {
  filters: ProposalFilter;
  sortOrder: boolean;
  limit: number;
  page: number;
};
@Component({
  selector: 'app-proposal-filter-home',
  templateUrl: './proposal-filter-home.component.html',
  styleUrls: ['./proposal-filter-home.component.scss'],
})
export class ProposalFilterHomeComponent implements OnInit {
  private static get emptyFilterParams(): ProposalFilter {
    return {
      searchTerm: '',
      procedures: [],
      acts: [],
      templates: [],
      roles: [],
    };
  }
  sortOrder = DEFAULT_SORT_ORDER;
  @ViewChild('filtersContainer') filtersContainer: ElementRef<HTMLElement>;
  @Output() onSearchInitiated: EventEmitter<string | null> = new EventEmitter();

  filterGroups: ProposalFilterGroup[] = [];
  form: FormGroup;
  private formChangesSub: Subscription;
  private destroy$ = new Subject<void>();
  constructor(
    private fb: FormBuilder,
    private proposalService: ProposalService,
    private translateService: TranslateService,
    private store: Store,
    private router: Router,
  ) {}

  ngOnInit(): void {
    const templateCatalog$ = this.proposalService.templateCatalog$.pipe(
      takeUntil(this.destroy$),
    );
    const i18nState$ = this.store
      .select(getI18nState)
      .pipe(takeUntil(this.destroy$));
    const filters$ = this.proposalService.filters$.pipe(
      takeUntil(this.destroy$),
    );

    combineLatest([
      templateCatalog$.pipe(take(1)),
      i18nState$.pipe(take(1)),
      filters$.pipe(take(1)),
    ]).subscribe(([catalog]) => {
      this.setupFilterGroups(catalog);
      this.buildForm();
      i18nState$.pipe(skip(1)).subscribe(() => this.setupFilterGroups(catalog));
      filters$.pipe(skip(1)).subscribe((filters) => this.patchForm(filters));
    });
  }

  private buildForm() {
    if (!this.form) {
      this.form = this.fb.group({});
    }
    // FIXME: remove old controls, while maintaining state
    this.form.addControl('searchTerm', new FormControl(''));
    this.filterGroups
      .flatMap((group) => group.filterOptions)
      .forEach((opt) => {
        this.form.addControl(opt.fieldName, new FormControl(opt.checked));
      });
  }

  buttonWatchForChanges() {
    const searchTermValue: string | null =
      this.form.get('searchTerm')?.value || null;
    this.onSearchInitiated.emit(searchTermValue);
    const filters = this.constructFiltersFromForm();
    this.proposalService.setFilters(filters);
  }

  private patchForm(filters: Partial<ProposalFilter>) {
    const patch = {} as any;

    if (filters.searchTerm !== undefined) {
      patch.searchTerm = filters.searchTerm;
    }

    const updateGroup = (group: string) => {
      const controlNamesChecked = filters[group].map(
        (key) => `${group}-${key}`,
      );
      Object.keys(this.form.value)
        .filter((name) => name.startsWith(`${group}-`))
        .forEach((name) => (patch[name] = controlNamesChecked.includes(name)));
    };
    const groupsToUpdate = Object.keys(filters).filter((key) =>
      Array.isArray(filters[key]),
    );
    groupsToUpdate.forEach(updateGroup);

    this.form.patchValue(patch, { emitEvent: false });
  }

  private constructFiltersFromForm(): ProposalFilter {
    const formValue = this.form.value;
    const checkedFormControlNames = Object.keys(formValue).filter(
      (name) => formValue[name] === true,
    );
    const filterOptions = this.filterGroups.flatMap((f) => f.filterOptions);

    const filters = checkedFormControlNames
      .map((name) => filterOptions.find((opt) => opt.fieldName === name))
      .filter(Boolean)
      .reduce((fs, filterOption) => {
        const [_, filterKey, filterVal] =
          filterOption.value.match(/^([^-]+)-(.*)/);
        switch (filterKey) {
          case 'procedures':
            fs.procedures.push(filterVal as ProcedureType);
            break;
          case 'acts':
            fs.acts.push(filterVal);
            break;
          case 'templates':
            fs.templates.push(filterVal);
            break;
          case 'roles':
            fs.roles.push(filterVal as Role);
            break;
          default:
            break;
        }
        return fs;
      }, ProposalFilterHomeComponent.emptyFilterParams);
    filters.searchTerm = formValue.searchTerm as string;

    return filters;
  }

  private setupFilterGroups(catalog: CatalogItem[]) {
    this.filterGroups = this.createFilters(catalog);
  }

  private createFilters(catalog: CatalogItem[]): ProposalFilterGroup[] {
    const catalogItemToOption =
      (group: keyof typeof groups) =>
      (item: CatalogItem): FilterOption => ({
        id: `${group}-${item.key}`,
        fieldName: `${group}-${item.key}`,
        label: this.proposalService.getTranslation(item.names),
        value: `${group}-${item.key}`,
        checked: false,
      });
    const roleToOption = (role: Role): FilterOption => ({
      id: `roles-${role}`,
      fieldName: `roles-${role}`,
      label: this.translateService.instant(
        `page.workspace.filter.filters.roles.${role.toLowerCase()}`,
      ),
      value: `roles-${role}`,
      checked: false,
    });
    const groups = this.groupFilterCatalogItems(catalog);
    return [
      {
        title: this.translateService.instant(
          'page.workspace.filter.procedures',
        ),
        filterOptions: groups.procedures.map(catalogItemToOption('procedures')),
      },
      {
        title: this.translateService.instant('page.workspace.filter.acts'),
        filterOptions: groups.acts.map(catalogItemToOption('acts')),
      },
      {
        title: this.translateService.instant('page.workspace.filter.templates'),
        filterOptions: groups.templates.map(catalogItemToOption('templates')),
      },
      {
        title: this.translateService.instant('page.workspace.filter.roles'),
        filterOptions: [
          'OWNER',
          'CONTRIBUTOR',
          'REVIEWER',
          'SUPPORT',
          'ADMIN',
          'USER',
        ].map(roleToOption),
      },
    ];
  }

  private groupFilterCatalogItems(catalog: CatalogItem[]) {
    const { proceduresDepth, actsDepth, templatesDepth } =
      this.getCatalogItemTypeDepths(catalog) ?? {};
    const groups = {
      procedures: [] as CatalogItem[],
      acts: [] as CatalogItem[],
      templates: [] as CatalogItem[],
    };

    if (!templatesDepth) {
      return groups;
    }

    const addCatalogItemToGroups = (item: CatalogItem, depth = 0) => {
      // i am commenting out this line of code since it seems that hidden isn't used for the groupping of the filters
      // instead for the filtering of the selection in the template tree
      // TODO : Confirm the remove of this code
      // if (item.hidden) {
      //   return;
      // }

      if (depth === proceduresDepth) {
        groups.procedures.push(item);
      } else if (depth === actsDepth) {
        groups.acts.push(item);
      } else if (depth === templatesDepth) {
        groups.templates.push(item);
      }

      if (item.type === 'CATEGORY' && item.enabled) {
        item.items.forEach((child) => addCatalogItemToGroups(child, depth + 1));
      }
    };

    catalog.forEach((item) => addCatalogItemToGroups(item));

    return groups;
  }

  private getCatalogItemTypeDepths(catalog: CatalogItem[]) {
    let templatesDepth: number;
    const findTemplateDepth = (item: CatalogItem, depth = 0) => {
      if (item.type === 'TEMPLATE') {
        templatesDepth = depth;
        return true;
      }
      return item.items.some((child) => findTemplateDepth(child, depth + 1));
    };
    catalog.some(findTemplateDepth);

    if (templatesDepth === undefined) {
      return;
    }
    return {
      proceduresDepth: templatesDepth - 2,
      actsDepth: templatesDepth - 1,
      templatesDepth,
    };
  }

  resetFilters() {
    this.proposalService.setFilters(
      ProposalFilterHomeComponent.emptyFilterParams,
    );
  }

  toggleSortOrder() {
    this.proposalService.setSortOrder(!this.sortOrder);
  }

  workspaceRoute() {
    this.router.navigate(['/workspace']);
  }
}

import { ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';

import { AppConfigService } from '@/core/services/app-config.service';
import {
  DEFAULT_LIMIT,
  DEFAULT_PAGE,
  DEFAULT_SEARCH,
  DEFAULT_SORT_ORDER,
  ProposalFilter,
} from '@/features/proposals/models';
import { ProposalService } from '@/features/proposals/services/proposal.service';
import { Document, ProcedureType } from '@/shared';
import { CreateProposalService } from '@/shared/services/create-proposal.service';
import { FormBuilder, FormGroup } from '@angular/forms';
import { ActivatedRoute, ParamMap, Params, Router } from '@angular/router';
import {
  EuiPaginationEvent,
  EuiPaginatorComponent,
} from '@eui/components/eui-paginator';
import {
  Observable,
  combineLatest,
  distinctUntilChanged,
  map,
  take,
} from 'rxjs';
import { ProposalFilterHomeComponent } from '../../components/ProposalFilterHome/proposal-filter-home/proposal-filter-home.component';
type ProposalsState = {
  filters: ProposalFilter;
  sortOrder: boolean;
  limit: number;
  page: number;
};

@Component({
  selector: 'app-landing-page',
  templateUrl: './landing-page.component.html',
  styleUrls: ['./landing-page.component.scss'],
})
export class LandingPageComponent implements OnInit {
  protected readonly homeUrl = document.baseURI;
  proposals$: Observable<Document[]>;
  limit$: Observable<number>;
  totalResults$: Observable<number>;
  sortOrder = DEFAULT_SORT_ORDER;
  public searchTerm: string;
  @ViewChild('paginatorComponent')
  paginatorComponent: EuiPaginatorComponent;
  @ViewChild('filters') filtersComponent: ProposalFilterHomeComponent;
  showProposalCard: boolean = false;
  constructor(
    private fb: FormBuilder,
    protected createProposalService: CreateProposalService,
    private proposalService: ProposalService,
    private cdr: ChangeDetectorRef,
    private appConfig: AppConfigService,
    private router: Router,
    private route: ActivatedRoute,
  ) {
    this.limit$ = this.proposalService.limit$;
    this.proposals$ = this.proposalService.proposals$;
    this.totalResults$ = this.proposalService.totalResults$;
  }
  form: FormGroup;
  ngOnInit() {
    this.proposalService.sortOrder$.subscribe((so) => (this.sortOrder = so));

    this.route.queryParamMap.subscribe((paramsMap) =>
      this.applyQueryParams(paramsMap),
    );

    combineLatest({
      filters: this.proposalService.filters$,
      sortOrder: this.proposalService.sortOrder$,
      limit: this.proposalService.limit$,
      page: this.proposalService.page$,
    })
      .pipe(
        map(LandingPageComponent.stateToQueryParams),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
      )
      .subscribe((params) => {
        this.setQueryParams(params);
      });
  }

  ngAfterViewInit(): void {
    // Sync service.page$ -> paginator
    this.proposalService.proposals$.pipe(take(1)).subscribe(() => {
      // waiting for `proposals$` required for initial value from queryParams
      this.proposalService.page$.subscribe((page) => {
        // `getPage` (?!) + timeout + `detectChanges()` required so that paginatorComponent gets updated
        this.paginatorComponent.getPage(page);
        setTimeout(() => this.cdr.detectChanges());
      });
    });
  }

  handleCreate() {
    this.createProposalService.openProposalCreateDialog();
  }

  handleUpload() {
    this.createProposalService.openProposalUploadDialog();
  }

  private setQueryParams(queryParams: Params) {
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: '',
    });
  }

  private applyQueryParams(paramsMap: ParamMap) {
    const { filters, limit, page } =
      LandingPageComponent.queryParamsToState(paramsMap);

    this.proposalService.setFilters(filters);
    this.proposalService.setLimit(limit);
    this.proposalService.setPage(page);
  }

  private static queryParamsToState(paramsMap: ParamMap): ProposalsState {
    const getIntParam = (name: string, defaultVal: number) => {
      const val = paramsMap.get(name);
      return typeof val === 'string' && /\d+/.test(val)
        ? Number.parseInt(val, 10)
        : defaultVal;
    };

    const filters: ProposalFilter = {
      procedures: paramsMap.getAll('procedures') as ProcedureType[],
      acts: paramsMap.getAll('acts'),
      templates: paramsMap.getAll('templates'),
      roles: paramsMap.getAll('roles') as ProposalFilter['roles'],
      searchTerm: paramsMap.get('searchTerm') ?? DEFAULT_SEARCH,
    };
    const sortOrder = paramsMap.get('sortOrder') === 'true';
    const limit = getIntParam('limit', DEFAULT_LIMIT);
    const page = getIntParam('page', DEFAULT_PAGE);

    return { filters, sortOrder, limit, page };
  }

  private static stateToQueryParams(state: ProposalsState): Params {
    const { filters, sortOrder, limit, page } = state;
    const queryParams = {} as Params;

    if (filters.procedures?.length) {
      queryParams.procedures = filters.procedures;
    }
    if (filters.acts?.length) {
      queryParams.acts = filters.acts;
    }
    if (filters.templates?.length) {
      queryParams.templates = filters.templates;
    }
    if (filters.roles?.length) {
      queryParams.roles = filters.roles;
    }
    if (filters.searchTerm?.length) {
      queryParams.searchTerm = filters.searchTerm;
    }
    if (sortOrder !== DEFAULT_SORT_ORDER) {
      queryParams.sortOrder = sortOrder;
    }
    if (limit !== DEFAULT_LIMIT) {
      queryParams.limit = limit;
    }
    if (page !== DEFAULT_PAGE) {
      queryParams.page = page;
    }

    return queryParams;
  }

  handlePagerChange($event: EuiPaginationEvent) {
    this.proposalService.setLimit($event.pageSize);
    this.proposalService.setPage($event.page);
  }

  toggleProposalCardVisibility(searchTerm: string | null): void {
    if (searchTerm) {
      // Logic to refresh the search with the new search term
      // This might involve calling a method on the proposalService or similar
      this.proposalService.setFilters({ searchTerm: searchTerm });
      this.showProposalCard = true; // Ensure the card is shown
    } else {
      // Hide the panel if there's no search term
      this.showProposalCard = false;
    }
  }
  
  resetFilter() {
    this.filtersComponent.resetFilters();
  }
}

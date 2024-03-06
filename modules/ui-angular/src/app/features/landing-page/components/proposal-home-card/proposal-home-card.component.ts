import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalsFiltersComponent } from '@/features/proposals/components';
import {
  DEFAULT_LIMIT,
  DEFAULT_PAGE,
  DEFAULT_SORT_ORDER,
  ProposalFilter,
} from '@/features/proposals/models';
import { ProposalService } from '@/features/proposals/services/proposal.service';
import { Document } from '@/shared';
import { PackagesRecentlyChanged } from '@/shared/models/package-recently-changed.model';
import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { UserState } from '@eui/base';
import {
  EuiPaginationEvent,
  EuiPaginatorComponent,
} from '@eui/components/eui-paginator';
import { Store } from '@ngrx/store';
import {
  BehaviorSubject,
  Observable,
  Subject,
  combineLatest,
  distinctUntilChanged,
  map,
  takeUntil,
} from 'rxjs';
import { LandingPageService } from '../../services/landing-page.service';
type ProposalsState = {
  filters: ProposalFilter;
  sortOrder: boolean;
  limit: number;
  page: number;
};
const NUMBER_OF_PACKAGES = 5;
@Component({
  selector: 'app-proposal-home-card',
  templateUrl: './proposal-home-card.component.html',
  styleUrls: ['./proposal-home-card.component.scss'],
})
export class ProposalHomeCardComponent implements OnInit {
  recentPackages: PackagesRecentlyChanged[] = [];
  private userState = new BehaviorSubject<UserState>({} as UserState);
  @Input() iconClass: string;
  @Input() labelKey: string;
  @Input() proposals: Document[];
  @Input() searchTerm: string;
  @ViewChild('paginatorComponent')
  paginatorComponent: EuiPaginatorComponent;
  @ViewChild('filters') filtersComponent: ProposalsFiltersComponent;
  sortOrder = DEFAULT_SORT_ORDER;
  showHeader: boolean = true;
  filters$: Observable<ProposalFilter>;
  limit$: Observable<number>;
  page$: Observable<number>;
  totalResults$: Observable<number>;
  userName: string;
  private destroy$: Subject<any> = new Subject();

  constructor(
    private proposalService: ProposalService,
    private config: AppConfigService,
    private router: Router,
    private route: ActivatedRoute,
    private landingPageService: LandingPageService,
    private store: Store<any>,
  ) {
    this.totalResults$ = this.proposalService.totalResults$;
    this.filters$ = this.proposalService.filters$;
    this.page$ = this.proposalService.page$;
    this.limit$ = this.proposalService.limit$;
  }

  ngOnInit() {
    this.proposalService.sortOrder$
      .pipe(takeUntil(this.destroy$))
      .subscribe((so) => (this.sortOrder = so));

    this.store
      .select('user')
      .pipe(takeUntil(this.destroy$))
      .subscribe((userState: UserState) => {
        this.userName = userState.firstName;
      });

    combineLatest({
      filters: this.proposalService.filters$,
      sortOrder: this.proposalService.sortOrder$,
      limit: this.proposalService.limit$,
      page: this.proposalService.page$,
    })
      .pipe(
        takeUntil(this.destroy$),
        map(ProposalHomeCardComponent.stateToQueryParams),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
      )
      .subscribe((params) => {
        this.setQueryParams(params);
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next(null);
    this.destroy$.complete();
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

  private setQueryParams(queryParams: Params) {
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: '',
    });
  }

  get shouldShowIcon(): boolean {
    return !!this.iconClass; // This ensures that `iconClass` is truthy (not null, undefined, or an empty string)
  }
  toggleHeaderVisibility() {
    console.log(this.showHeader);
    this.showHeader = !this.showHeader;
  }

  toggleSortOrder() {
    this.proposalService.setSortOrder(!this.sortOrder);
  }

  trackProposal(_index: number, proposal: Document) {
    return proposal?.id ?? undefined;
  }

  geContributionStatus(proposal: Document) {
    const contributionStatus =
      proposal.cloneProposalMetadataVO?.revisionStatus ===
      'Sent for contribution'
        ? 'sent'
        : 'ready';

    return proposal.cloneProposalMetadataVO !== null
      ? contributionStatus
      : null;
  }

  handlePagerChange($event: EuiPaginationEvent) {
    this.proposalService.setLimit($event.pageSize);
    this.proposalService.setPage($event.page);
  }

  getPackagesForUser(userName: string, numberOfRecentPackages: number) {
    this.landingPageService
      .findRecentPackagesForUser(userName, numberOfRecentPackages)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (packages) => {
          this.recentPackages = packages;
        },
        error: (error) => {
          console.error('Error fetching recent packages', error);
        },
      });
  }

  removeSpaces(name: string): string {
    return name.replace(/\s+/g, '');
  }
  protected readonly DEFAULT_SORT_ORDER = DEFAULT_SORT_ORDER;
}

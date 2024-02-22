import { AppConfigService } from '@/core/services/app-config.service';
import { ProposalService } from '@/features/proposals/services/proposal.service';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute, NavigationEnd } from '@angular/router';
import { EuiBreadcrumbService } from '@eui/components/layout';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-landing-page',
  templateUrl: './landing-page.component.html',
  styleUrls: ['./landing-page.component.scss'],
})
export class LandingPageComponent implements OnInit {
  protected readonly homeUrl = document.baseURI;

  constructor() {}

  ngOnInit() {}
}

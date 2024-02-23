import { Component, OnInit } from '@angular/core';

import { CreateProposalService } from '@/shared/services/create-proposal.service';

@Component({
  selector: 'app-landing-page',
  templateUrl: './landing-page.component.html',
  styleUrls: ['./landing-page.component.scss'],
})
export class LandingPageComponent implements OnInit {
  protected readonly homeUrl = document.baseURI;

  constructor(protected createProposalService: CreateProposalService) {}

  ngOnInit() {}

  handleCreate() {
    this.createProposalService.openProposalCreateDialog();
  }

  handleUpload() {
    this.createProposalService.openProposalUploadDialog();
  }
}

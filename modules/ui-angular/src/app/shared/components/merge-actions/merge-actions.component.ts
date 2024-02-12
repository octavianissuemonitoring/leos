/* eslint-disable simple-import-sort/imports */
import { HttpClient } from '@angular/common/http';
import {
  ChangeDetectorRef,
  Component, HostListener,
  Input,
  OnDestroy,
  OnInit,
} from '@angular/core';
import { Subject, takeUntil } from 'rxjs';

import { AppConfigService } from '@/core/services/app-config.service';
import { CKEditorService } from '@/features/akn-document/services/ckeditor.service';
import { DocumentConfig, LeosConfig, Permission } from '@/shared';
import { DocumentService } from '@/shared/services/document.service';

import {MergeActionsService} from "@/features/akn-document/services/merge-actions.service";
import {
  CONTRIBUTION_SELECTED,
  ContributionActionAttrValue,
  MERGE_ACTION_ATTR,
  MergeActionVO
} from "@/shared/models/merge-action-vo.model";
import {ContributionVO} from "@/shared/models/contribution-vo.model";

@Component({
  selector: 'app-merge-actions',
  styleUrls: ['./merge-actions.component.scss'],
  templateUrl: './merge-actions.component.html',
})
export class MergeActionsComponent implements OnInit, OnDestroy {
  documentConfig: DocumentConfig;
  leosConfig: LeosConfig;
  @Input()
  contribution: ContributionVO;

  isShown = false;
  canAcceptTrackChanges: boolean;
  canRejectTrackChanges: boolean;
  currentElement: HTMLElement;
  actions: HTMLElement;
  movedToId: string;
  movedFromId: string;
  private screenHeight: number;
  private screenWidth: number;
  private destroy$ = new Subject();
  private mouseLocation: { left: number; top: number } = { left: 0, top: 0 };

  constructor(
    private http: HttpClient,
    private doc: DocumentService,
    private ref: ChangeDetectorRef,
    private mergeActionsService: MergeActionsService,
    private ckEditorService: CKEditorService,
    private appConfigService: AppConfigService,
  ) {
    mergeActionsService.showMenu$.subscribe((data) => {
      if (data) {
        this.showMenu(data);
      }
    });
  }

  @HostListener('document:click', ['$event'])
  clickout(event) {
    if(this.actions && !this.actions.contains(event.target)) {
      this.clickedOutside();
    }
  }
  @HostListener('window:resize', ['$event'])
  onResize(event?) {
    this.screenHeight = window.innerHeight;
    this.screenWidth = window.innerWidth;
  }

  ngOnInit() {
    this.screenHeight = window.innerHeight;
    this.screenWidth = window.innerWidth;
    this.doc.permissions$.subscribe((perms) => this.setMenuState(perms));
    this.doc.documentConfig$
      .pipe(takeUntil(this.destroy$))
      .subscribe((config) => {
        this.documentConfig = config;
      });
    this.appConfigService.config
      .pipe(takeUntil(this.destroy$))
      .subscribe((config) => {
        this.leosConfig = config;
      });
  }

  setMenuState(permissions: Permission[]) {
    this.canAcceptTrackChanges =
      permissions.includes('CAN_ACCEPT_CHANGES') &&
      (!this.documentConfig?.clonedProposal ||
        (this.documentConfig?.clonedProposal &&
          this.leosConfig?.user.roles.includes('SUPPORT')));
    this.canRejectTrackChanges = permissions.includes('CAN_REJECT_CHANGES');
  }

  seeTrackChanges() {
    return this.ckEditorService.getSeeTrackChangesState();
  }

  get locationCss() {
    const menuWidth = 270;
    const left = (this.mouseLocation.left + menuWidth > this.screenWidth) ? this.screenWidth - menuWidth
      : this.mouseLocation.left;
    return {
      position: 'fixed',
      display: this.isShown ? 'block' : 'none',
      left: left + 'px',
      top: this.mouseLocation.top + 'px',
      width: (menuWidth-20) + 'px',
      zIndex: 99,
    };
  }

  clickedOutside() {
    this.isShown = false; // hide the menu
  }

  // show the menu and set the location of the mouse
  showMenu(data: {event: MouseEvent, element: HTMLElement, actions: HTMLElement}) {
    this.isShown = true;
    this.currentElement = data.element;
    this.actions = data.actions;
    this.mouseLocation = {
      left: data.event.clientX,
      top: data.event.clientY,
    };
    this.mergeActionsService.getAction(this.currentElement);
    this.ref.markForCheck();
  }

  canUserAcceptChanges() {
    return this.canAcceptTrackChanges;
  }

  canUserRejectChanges() {
    return this.canRejectTrackChanges;
  }

  onAccept() {
    this.currentElement.classList.add(CONTRIBUTION_SELECTED);
    this.currentElement.setAttribute(MERGE_ACTION_ATTR, ContributionActionAttrValue.ACCEPT);
    const action: MergeActionVO = {action: "", contributionVO: undefined, elementId: "", elementState: "", elementTagName: "", withTrackChanges: false};
    action.elementId = this.currentElement.getAttribute('id').replace('revision-', '');
    action.elementState = this.mergeActionsService.getAction(this.currentElement);
    action.action = ContributionActionAttrValue.ACCEPT;
    action.withTrackChanges = false;
    action.elementTagName = this.currentElement.tagName.toLowerCase();
    action.contributionVO = this.contribution;

    this.mergeActionsService.addMergeActionList(action);
  }

  onAcceptWithTC() {
    this.currentElement.classList.add(CONTRIBUTION_SELECTED);
    this.currentElement.setAttribute(MERGE_ACTION_ATTR, ContributionActionAttrValue.ACCEPT_TC);
    const action: MergeActionVO = {action: "", contributionVO: undefined, elementId: "", elementState: "", elementTagName: "", withTrackChanges: false};
    action.elementId = this.currentElement.getAttribute('id').replace('revision-', '');
    action.elementState = this.mergeActionsService.getAction(this.currentElement);
    action.action = ContributionActionAttrValue.ACCEPT_TC;
    action.withTrackChanges = true;
    action.elementTagName = this.currentElement.tagName.toLowerCase();
    action.contributionVO = this.contribution;

    this.mergeActionsService.addMergeActionList(action);
  }

  onMarkProcessed() {
    this.currentElement.classList.add(CONTRIBUTION_SELECTED);
    this.currentElement.setAttribute(MERGE_ACTION_ATTR, ContributionActionAttrValue.PROCESSED);
    const action: MergeActionVO = {action: "", contributionVO: undefined, elementId: "", elementState: "", elementTagName: "", withTrackChanges: false};
    action.elementId = this.currentElement.getAttribute('id').replace('revision-', '');
    action.elementState = this.mergeActionsService.getAction(this.currentElement);
    action.action = ContributionActionAttrValue.PROCESSED;
    action.withTrackChanges = true;
    action.elementTagName = this.currentElement.tagName.toLowerCase();
    action.contributionVO = this.contribution;

    this.mergeActionsService.addMergeActionList(action);
  }

  ngOnDestroy(): void {
    this.destroy$.next(null);
    this.destroy$.complete();
  }
}

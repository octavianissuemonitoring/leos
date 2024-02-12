/* eslint-disable simple-import-sort/exports */
import { ContributionVO } from './contribution-vo.model';

export interface MergeActionItem {
  action: string;
  elementState: string;
  elementId: string;
  elementTagName: string;
  withTrackChanges: boolean;
}

export interface MergeActionVO extends MergeActionItem {
  contributionVO: ContributionVO;
}

export enum ContributionActionAttrValue {
  ACCEPT = "ACCEPT",
  ACCEPT_TC = "ACCEPT_TC",
  PROCESSED = "PROCESSED",
}

const CONTRIBUTION_SELECTED = "selected-contribution-wrapper";
const MERGE_CONTRIBUTION = "merge-contribution-wrapper";
const MERGE_ACTION_ATTR = "leos:mergeAction"
export {CONTRIBUTION_SELECTED, MERGE_CONTRIBUTION,  MERGE_ACTION_ATTR};

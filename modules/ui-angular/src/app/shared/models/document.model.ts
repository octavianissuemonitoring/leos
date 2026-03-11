/** AKA `DocumentVO` in Java code */
import {DocumentRole, Profile} from '@/shared';

import { TocItem } from './toc.model';

export interface Document {
  id: string;
  title: string;
  createdBy: string; // Username
  createdOn: number; // TimestampMs
  updatedBy: string; // Username
  updatedOn: number; // TimestampMs
  pkgLastUpdatedBy: string; // Username
  pkgLastUpdatedOn: number; // TimestampMs
  language: string; // LanguageCode - eg "EN"
  template: string; // TemplateKey
  docNumber: number;
  source: unknown | null; // FIXME: docs say `byte[]`
  uploaded: boolean;
  versionSeriesId: string | null;
  ref: string | null;
  documentType: string;
  procedureType: ProcedureType | null;
  actType: ActType | null;
  childDocuments: Document[];
  collaborators: Collaborator[];
  metadata: Metadata;
  name: string | null;
  metadataDocument: LeosMetadata | null;
  cloneProposalMetadataVO: ClonedProposalMetadata | null;
  category: DocumentType; //??
  translatedProposals: Document[];
  creationOptions: string;
  targetProposalReference: string | null;
  targetProposalDate: Date | null;
  correctionInformation: string | null;
  showCorrigendumAddendum : boolean;
  proposalType: string | null;
  proposalTargetLang: string[] | null;
  allTargetLangSelected: boolean;
  finalVersion: boolean;
  detailsTabExclusions: DetailsTabExclusions | null;
}

export interface ProposalDetailsLists {
  proposalRefTypes: string[] | null;
  institionalRefsTypes: string[] | null;
  interInstitionalRefsTypes: string[] | null;
  adoptionPlaces: string[] | null;
  specialMentions: string[] | null;
  languages: string[] | null;
  commissionerTitles: string[] | null;
  templateSignatures: SignatureMetadata[] | null;
}

export interface ProposalDetails {
  document: Document;
  proposalDetailsLists: ProposalDetailsLists;
}

export interface SignatureMetadata {
  specialMention: string | null;
  signingCommissioner: string | null;
  commissionerTitle: string | null;
  signingCommissioners: string[];
}

/** AKA `MetadataVO` in Java code */
//used in proposal.metadata
export interface Metadata {
  docStage: string | null;
  docType: string | null;
  docPurpose: string | null;
  packageTitle: string | null;
  internalRef: string | null;
  securityLevel: SecurityLevel;
  language: string | null; // LanguageCode
  eeaRelevance: boolean;
  templateName: string | null;
  template: string | null;
  docTemplate: string | null;
  title: string | null;
  index: string | null;
  number: string | null;
  authenticLang: string[] | null;
  isAuthenticLang: AuthenticLanguage | null;
  coverPageType: CoverPageType | null;
  documentCollectionName: string;
  verticalShift: string;
  crossReferences: string[];
  adoptionPlace: string | null;
  adoptionDate: Date | null;
  institutionalReference: string | null;
  institutionalReferenceFinalVersion: Boolean | null;
  interInstitutionalReference: string | null;
  signatures: SignatureMetadata[] | null;
  stamp: boolean | null;
  customTemplateAct: boolean;
  availableLangs: string;
  isPublished: boolean;
  diffusionVersion: string | null;
}
//used in document-config.documentsmetadata
export interface DocumentsMetadata {
  category: string;
  clonedRef: null;
  docTemplate: string;
  docVersion: string;
  eeaRelevance: boolean;
  index: number;
  language: string;
  number: string;
  objectId: null;
  purpose: string;
  ref: string;
  stage: string;
  template: string;
  title: string;
  callbackAddress: string;
  imported: boolean;
}
export interface LeosMetadata {
  category: DocumentType;
  stage: string;
  type: string;
  purpose: string;
  template: string;
  language: string;
  docTemplate: string;
  ref: string;
  objectId: string;
  docVersion: string;
  eeaRelevance: boolean;
  callbackAddress: string;
  imported: boolean;
}

/** AKA `CloneProposalMetadataVO` in Java code */
export interface ClonedProposalMetadata {
  legFileName: string;
  targetUser: string; // Username??
  creationDate: number; // TimestampMs??
  revisionStatus: string;
  clonedProposal: boolean;
  clonedFromRef: string;
  clonedFromObjectId: string;
  originRef: string;
  cloneProposalRef: string;
  externalClone: boolean;
}

export interface DocumentConfig {
  articleTypesConfig: ArticleType;
  documentsMetadata: DocumentsMetadata[];
  internalRef: string;
  listNumberConfigJsonArray: any;
  numberingConfig: NumberingConfig[];
  refConfigs: RefConfig[];
  tocItems: TocItem[];
  proposalMetadata: LeosMetadata;
  alternateConfigs: AlternateConfig;
  levelItemVO: LevelItemVO;
  tocRules: TocRules;
  trackChangesEnabled: boolean;
  trackChangesShowed: boolean;
  clonedProposal: boolean;
  langGroup: string;
  contextRole: DocumentRole;
  profile: Profile;
  leosSwitchLevelArticle: boolean;
}

export interface TocRules {
  [key: string]: TocItem[];
}

export interface LevelItemVO {
  id: string;
  levelNum: string;
  number: string;
  origin: string;
}

export interface AlternateConfig {
  profile: string;
  type: string;
}

export interface ArticleType {
  DEFINITION: ArticleTypeConfig;
  REGULAR: ArticleTypeConfig;
}

export interface ArticleTypeConfig {
  attributeName: string;
  attributeValue: string;
}

export interface NumberingConfig {
  description: string;
  level: Level;
  levels: Levels;
  msgValidationError: string;
  numbered: true;
  prefix: '';
  regex: string; // deprecated
  regexJS: string;
  sequence: string;
  suffix: string;
  type: NumberingType;
}
export interface RefConfig {
  internalRef: boolean;
  authorialNote: boolean;
  language: string;
}
export interface Levels {
  levels: Level[];
}
export interface Level {
  depth: string;
  numberingType: NumberingType;
}

export interface AutoNumbering {
  langNumConfigs: LangNumConfig[];
}

export interface LangNumConfig {
  numberingTypes: NumberingType[];
  langGroup: string;
  auto: boolean;
}

export type NumberingType =
  | 'NONE'
  | 'ARABIC'
  | 'ARABIC_POSTFIXDOT'
  | 'ARABIC_PARENTHESIS'
  | 'ALPHA_LOWER_PARENTHESIS'
  | 'ROMAN_LOWER_PARENTHESIS'
  | 'ROMAN_UPPER'
  | 'BULLET_BLACK_CIRCLE'
  | 'BULLET_WHITE_CIRCLE'
  | 'BULLET_BLACK_SQUARE'
  | 'BULLET_WHITE_SQUARE'
  | 'BULLET_NUM'
  | 'INDENT'
  | 'HIGHER_ELEMENT_NUM'
  | 'POINT_NUM'
  | 'POINT_NUM_DEF'
  | 'LEVEL_NUM'
  | 'DIVISION_NUM'
  | 'ROMAN_UPPER_POSTFIXDOT'
  | 'ROMAN_UPPER_POSTFIXPARENTHESIS'
  | 'ALPHA_UPPER_POSTFIXDOT'
  | 'ALPHA_UPPER_POSTFIXPARENTHESIS';

/** AKA `LeosCategory` in Java code */
export type DocumentType =
  | 'PROPOSAL'
  | 'MEMORANDUM'
  | 'BILL'
  | 'ANNEX'
  | 'STAT_DIGIT_FINANC_LEGIS'
  | 'COUNCIL_EXPLANATORY'
  | 'MEDIA'
  | 'CONFIG'
  | 'LEG'
  | 'STRUCTURE'
  | 'EXPORT'
  | 'COVERPAGE';

export enum DocumentTypeEnum {
    PROPOSAL = 'PROPOSAL',
    MEMORANDUM = 'MEMORANDUM',
    BILL = 'BILL',
    ANNEX = 'ANNEX',
    STAT_DIGIT_FINANC_LEGIS = 'STAT_DIGIT_FINANC_LEGIS',
    COUNCIL_EXPLANATORY = 'COUNCIL_EXPLANATORY',
    MEDIA = 'MEDIA',
    CONFIG = 'CONFIG',
    LEG = 'LEG',
    STRUCTURE = 'STRUCTURE',
    EXPORT = 'EXPORT',
    COVERPAGE = 'COVERPAGE',
}

export type ProcedureType =
  | 'ORDINARY_LEGISLATIVE_PROC'
  | 'AUTONOMOUS_ACT'
  | 'OTHER_ACT'
  | 'STAFF_WORKING_DOCUMENT';

export type ActType = 'REGULATION' | 'DIRECTIVE' | 'DECISION';

export type AuthenticLanguage = 'PROPOSAL_LANGUAGE' | 'NON_PROPOSAL_LANGUAGE' | 'FALSE' | 'ALL';

export type CoverPageType = 'STANDARD' | 'EUROPA_EURLEX' | 'COMMITEE_EXPERTS_GROUP';

export interface DetailsTabExclusions {
  eea?: boolean;
  coverPageSection?: boolean;
  coverPageOptions?: CoverPageType[];
}

export interface Collaborator {
  id: string;
  name?: string;
  login: string;
  entity: Entity;
  role: DocumentRole;
  additionalRole?: DocumentRole;
  clientSystem?: ClientSystem;
}

export interface ClientSystem {
  clientId: string;
  displayName: string;
}

export interface Entity {
  id: string;
  name: string;
  organizationName: string;
}

export interface CollaboratorRequest {
  userId: string;
  roleName: string;
  connectedDG: string;
}

export interface CollaboratorsBulkRequest {
  collaborators: CollaboratorRequest[];
}

export type SecurityLevel = 'STANDARD' | 'SENSITIVE';

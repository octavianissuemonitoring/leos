export type DocumentRole = 'OWNER' | 'CONTRIBUTOR' | 'REVIEWER' | 'AUTHOR' | 'VIEWER';

export class DocInfo {
    public xml: string;
    public proposalRef: string;

    constructor(xml: string, proposalRef: string) {
        this.xml = xml;
        this.proposalRef = proposalRef;
    }
}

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
  category: DocumentType;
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
  institutionalReferenceFinalVersion: boolean | null;
  interInstitutionalReference: string | null;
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

export type SecurityLevel = 'STANDARD' | 'SENSITIVE';

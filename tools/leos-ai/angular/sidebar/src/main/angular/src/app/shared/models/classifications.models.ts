export class Classification {
    id: number;
    legal_provision_eId: string;
    legal_resource_celex: string;
    article_heading: string;
    text: string;
    explanation: string;
    category?: string[];
    validated: boolean;
    pipeline: string;
    updated_at: Date;
    selected: boolean;
}

export type Classifications = Classification[];

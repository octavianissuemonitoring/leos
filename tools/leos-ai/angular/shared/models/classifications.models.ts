export type Classification = {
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
    hover: boolean;
    coordinates: DOMRect;
    order: number;
    label: string;
}

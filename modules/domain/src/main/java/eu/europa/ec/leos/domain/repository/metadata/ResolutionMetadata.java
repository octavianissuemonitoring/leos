package eu.europa.ec.leos.domain.repository.metadata;

import eu.europa.ec.leos.domain.repository.LeosCategory;

public final class ResolutionMetadata extends LeosMetadata {

    public ResolutionMetadata(String stage, String type, String purpose, String template, String language, String docTemplate, String ref, String objectId, String docVersion, boolean eeaRelevance) {
        this(stage, type, purpose, template, language, docTemplate, ref, null, objectId, docVersion, eeaRelevance);
    }

    public ResolutionMetadata(String stage, String type, String purpose, String template, String language, String docTemplate, String ref, String packageRef, String objectId, String docVersion, boolean eeaRelevance) {
        super(LeosCategory.RESOLUTION, stage, type, purpose, template, language, docTemplate, ref, packageRef, objectId, docVersion, eeaRelevance);
    }

    public ResolutionMetadataBuilder builder() {
        return new ResolutionMetadataBuilder(this);
    }
    public static final class ResolutionMetadataBuilder {
        private String stage;
        private String type;
        private String purpose;
        private String template;
        private String language;
        private String docTemplate;
        private String ref;
        private String objectId;
        private String docVersion;
        private boolean eeaRelevance;
        private String packageRef;
        private ResolutionMetadataBuilder() {
        }
        private ResolutionMetadataBuilder(ResolutionMetadata metadata) {
            this.stage = metadata.stage;
            this.type = metadata.type;
            this.purpose = metadata.purpose;
            this.template = metadata.template;
            this.language = metadata.language;
            this.docTemplate = metadata.docTemplate;
            this.ref = metadata.ref;
            this.objectId = metadata.objectId;
            this.docVersion = metadata.docVersion;
            this.eeaRelevance = metadata.eeaRelevance;
            this.packageRef = metadata.packageRef;
        }
        public ResolutionMetadataBuilder withStage(String stage) {
            this.stage = stage;
            return this;
        }
        public ResolutionMetadataBuilder withType(String type) {
            this.type = type;
            return this;
        }
        public ResolutionMetadataBuilder withPurpose(String purpose) {
            this.purpose = purpose;
            return this;
        }
        public ResolutionMetadataBuilder withTemplate(String template) {
            this.template = template;
            return this;
        }
        public ResolutionMetadataBuilder withLanguage(String language) {
            this.language = language;
            return this;
        }
        public ResolutionMetadataBuilder withDocTemplate(String docTemplate) {
            this.docTemplate = docTemplate;
            return this;
        }
        public ResolutionMetadataBuilder withRef(String ref) {
            this.ref = ref;
            return this;
        }
        public ResolutionMetadataBuilder withObjectId(String objectId) {
            this.objectId = objectId;
            return this;
        }
        public ResolutionMetadataBuilder withDocVersion(String docVersion) {
            this.docVersion = docVersion;
            return this;
        }
        public ResolutionMetadataBuilder withEeaRelevance(boolean eeaRelevance) {
            this.eeaRelevance = eeaRelevance;
            return this;
        }
        public ResolutionMetadataBuilder withPackageRef(String packageRef) {
            this.packageRef = packageRef;
            return this;
        }

        public ResolutionMetadata build() {
            return new ResolutionMetadata(this.stage, this.type, this.purpose, this.template, this.language, this.docTemplate, this.ref, this.packageRef, this.objectId, this.docVersion, this.eeaRelevance);
        }
    }
}

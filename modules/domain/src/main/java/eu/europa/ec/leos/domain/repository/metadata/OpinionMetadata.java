package eu.europa.ec.leos.domain.repository.metadata;

import eu.europa.ec.leos.domain.repository.LeosCategory;

public final class OpinionMetadata extends LeosMetadata {

    public OpinionMetadata(String stage, String type, String purpose, String template, String language, String docTemplate, String ref, String objectId, String docVersion, boolean eeaRelevance) {
        this(stage, type, purpose, template, language, docTemplate, ref, null, objectId, docVersion, eeaRelevance);
    }

    public OpinionMetadata(String stage, String type, String purpose, String template, String language, String docTemplate, String ref, String packageRef, String objectId, String docVersion, boolean eeaRelevance) {
        super(LeosCategory.OPINION, stage, type, purpose, template, language, docTemplate, ref, packageRef, objectId, docVersion, eeaRelevance);
    }

    public OpinionMetadataBuilder builder() {
        return new OpinionMetadataBuilder(this);
    }
    public static final class OpinionMetadataBuilder {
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
        private OpinionMetadataBuilder() {
        }
        private OpinionMetadataBuilder(OpinionMetadata metadata) {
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
        public OpinionMetadataBuilder withStage(String stage) {
            this.stage = stage;
            return this;
        }
        public OpinionMetadataBuilder withType(String type) {
            this.type = type;
            return this;
        }
        public OpinionMetadataBuilder withPurpose(String purpose) {
            this.purpose = purpose;
            return this;
        }
        public OpinionMetadataBuilder withTemplate(String template) {
            this.template = template;
            return this;
        }
        public OpinionMetadataBuilder withLanguage(String language) {
            this.language = language;
            return this;
        }
        public OpinionMetadataBuilder withDocTemplate(String docTemplate) {
            this.docTemplate = docTemplate;
            return this;
        }
        public OpinionMetadataBuilder withRef(String ref) {
            this.ref = ref;
            return this;
        }
        public OpinionMetadataBuilder withObjectId(String objectId) {
            this.objectId = objectId;
            return this;
        }
        public OpinionMetadataBuilder withDocVersion(String docVersion) {
            this.docVersion = docVersion;
            return this;
        }
        public OpinionMetadataBuilder withEeaRelevance(boolean eeaRelevance) {
            this.eeaRelevance = eeaRelevance;
            return this;
        }
        public OpinionMetadataBuilder withPackageRef(String packageRef) {
            this.packageRef = packageRef;
            return this;
        }

        public OpinionMetadata build() {
            return new OpinionMetadata(this.stage, this.type, this.purpose, this.template, this.language, this.docTemplate, this.ref, this.packageRef, this.objectId, this.docVersion, this.eeaRelevance);
        }
    }
}

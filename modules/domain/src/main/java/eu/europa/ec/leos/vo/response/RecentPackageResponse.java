package eu.europa.ec.leos.vo.response;

import java.math.BigDecimal;

public class RecentPackageResponse {

    private String rank;
    private BigDecimal packageId;
    private String greatestLastDate;
    private BigDecimal documentId;
    private String ref;
    private String title;

    public String getRank() {
        return rank;
    }

    public BigDecimal getPackageId() {
        return packageId;
    }

    public String getGreatestLastDate() {
        return greatestLastDate;
    }

    public BigDecimal getDocumentId() {
        return documentId;
    }

    public String getRef() {
        return ref;
    }

    public String getTitle() {
        return title;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public void setPackageId(BigDecimal packageId) {
        this.packageId = packageId;
    }

    public void setGreatestLastDate(String greatestLastDate) {
        this.greatestLastDate = greatestLastDate;
    }

    public void setDocumentId(BigDecimal documentId) {
        this.documentId = documentId;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

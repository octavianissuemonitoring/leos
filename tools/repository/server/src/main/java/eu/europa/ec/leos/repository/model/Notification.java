package eu.europa.ec.leos.repository.model;

import eu.europa.ec.leos.repository.security.EncodeValue;

public class Notification {
    private Long start;
    private Long end;
    private Long newsTimestamp;
    private String title;
    @EncodeValue
    private String body;

    public Long getStart() {
        return start;
    }

    public void setStart(Long start) {
        this.start = start;
    }

    public Long getEnd() {
        return end;
    }

    public void setEnd(Long end) {
        this.end = end;
    }

    public Long getNewsTimestamp() {
        return newsTimestamp;
    }

    public void setNewsTimestamp(Long newsTimestamp) {
        this.newsTimestamp = newsTimestamp;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}

package com.seniorcare.common.network.response;

/**
 * 부모 연결 응답
 */
public class LinkParentResponse {
    private long parentId;
    private String parentName;
    private String message;

    public long getParentId() {
        return parentId;
    }

    public void setParentId(long parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

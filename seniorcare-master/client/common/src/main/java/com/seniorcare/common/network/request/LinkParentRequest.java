package com.seniorcare.common.network.request;

/**
 * 부모 연결 요청
 */
public class LinkParentRequest {
    private long childId;
    private String linkCode;

    public LinkParentRequest(long childId, String linkCode) {
        this.childId = childId;
        this.linkCode = linkCode;
    }

    public long getChildId() {
        return childId;
    }

    public void setChildId(long childId) {
        this.childId = childId;
    }

    public String getLinkCode() {
        return linkCode;
    }

    public void setLinkCode(String linkCode) {
        this.linkCode = linkCode;
    }
}

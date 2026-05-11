package com.example.learningplatform.vo;

import com.example.learningplatform.entity.Resource;

import java.io.Serializable;

/**
 * 推荐资源VO类
 * 包含资源信息和推荐理由
 */
public class RecommendedResourceVO implements Serializable {

    private Resource resource;
    private String reason;
    private String reasonType;

    public RecommendedResourceVO() {
    }

    public RecommendedResourceVO(Resource resource, String reason, String reasonType) {
        this.resource = resource;
        this.reason = reason;
        this.reasonType = reasonType;
    }

    public Resource getResource() {
        return resource;
    }

    public void setResource(Resource resource) {
        this.resource = resource;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReasonType() {
        return reasonType;
    }

    public void setReasonType(String reasonType) {
        this.reasonType = reasonType;
    }

    public static RecommendedResourceVO create(Resource resource, String reason, String reasonType) {
        return new RecommendedResourceVO(resource, reason, reasonType);
    }
}
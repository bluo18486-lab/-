package com.example.learningplatform.service;

import com.example.learningplatform.entity.ResourceTag;

import java.util.List;

public interface ResourceTagService {
    List<ResourceTag> getTagList(int page, int size);
    List<ResourceTag> getHotTags(int limit);
    ResourceTag createTag(String name);
    boolean deleteTag(Long id);
    ResourceTag getTagByName(String name);
    List<ResourceTag> getTagsByResourceId(Long resourceId);
}
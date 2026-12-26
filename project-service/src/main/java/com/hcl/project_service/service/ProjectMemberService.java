package com.hcl.project_service.service;

import java.util.List;

public interface ProjectMemberService {
    void add(Long projectId, Long userId, String token);
    List<Long> list(Long projectId, String token);
}

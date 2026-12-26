package com.hcl.people_service.service;

import com.hcl.people_service.dto.*;
import java.util.List;

public interface SkillService {

    SkillResponse createSkill(Long callerId, String name);

    List<SkillResponse> getAllSkills(Long callerId);
}

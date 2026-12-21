package cn.hengshu.hrm.module.performance.controller.vo;

import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceAssessmentDO;
import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceQuotaDO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AssessmentDetailVO {

    private PerformanceAssessmentDO assessment;

    private List<PerformanceQuotaDO> quotas;
}
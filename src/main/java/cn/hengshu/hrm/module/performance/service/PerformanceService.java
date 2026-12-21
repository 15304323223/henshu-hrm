package cn.hengshu.hrm.module.performance.service;

import cn.hengshu.hrm.framework.common.PageParam;
import cn.hengshu.hrm.framework.common.PageResult;
import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.employee.dal.mysql.EmployeeMapper;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentDetailVO;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentSaveReqVO;
import cn.hengshu.hrm.module.performance.controller.vo.AssessmentScoreReqVO;
import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceAssessmentDO;
import cn.hengshu.hrm.module.performance.dal.dataobject.PerformanceQuotaDO;
import cn.hengshu.hrm.module.performance.dal.mysql.PerformanceAssessmentMapper;
import cn.hengshu.hrm.module.performance.dal.mysql.PerformanceQuotaMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 绩效服务。
 * 自评/复核都是「多表写入 + 加权计算」，必须在一个事务里，任何一条指标更新失败都要整体回滚。
 */
@Service
public class PerformanceService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final BigDecimal WEIGHT_TOLERANCE = new BigDecimal("0.01");

    private final PerformanceAssessmentMapper assessmentMapper;
    private final PerformanceQuotaMapper quotaMapper;
    private final EmployeeMapper employeeMapper;

    public PerformanceService(PerformanceAssessmentMapper assessmentMapper,
                              PerformanceQuotaMapper quotaMapper,
                              EmployeeMapper employeeMapper) {
        this.assessmentMapper = assessmentMapper;
        this.quotaMapper = quotaMapper;
        this.employeeMapper = employeeMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createAssessment(AssessmentSaveReqVO reqVO) {
        if (reqVO.getAssessMonth() < 1 || reqVO.getAssessMonth() > 12) {
            throw new ServiceException(CommonResultCode.BAD_REQUEST, "考核月份必须在 1-12 之间");
        }
        if (employeeMapper.selectById(reqVO.getEmployeeId()) == null) {
            throw new ServiceException(CommonResultCode.EMPLOYEE_NOT_EXISTS, "被考核员工不存在");
        }
        BigDecimal totalWeight = reqVO.getQuotas().stream()
                .map(AssessmentSaveReqVO.QuotaItem::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.subtract(ONE_HUNDRED).abs().compareTo(WEIGHT_TOLERANCE) > 0) {
            throw new ServiceException(CommonResultCode.ASSESSMENT_WEIGHT_ERROR,
                    "指标权重合计必须为 100%，当前为 " + totalWeight.stripTrailingZeros().toPlainString() + "%");
        }

        PerformanceAssessmentDO assessment = new PerformanceAssessmentDO();
        assessment.setName(reqVO.getName());
        assessment.setAssessYear(reqVO.getAssessYear());
        assessment.setAssessMonth(reqVO.getAssessMonth());
        assessment.setEmployeeId(reqVO.getEmployeeId());
        assessment.setStatus(0);
        assessmentMapper.insert(assessment);

        int sort = 1;
        for (AssessmentSaveReqVO.QuotaItem item : reqVO.getQuotas()) {
            PerformanceQuotaDO quota = new PerformanceQuotaDO();
            quota.setAssessmentId(assessment.getId());
            quota.setName(item.getName());
            quota.setWeight(item.getWeight());
            quota.setScoreType(item.getScoreType() == null ? 1 : item.getScoreType());
            quota.setTargetValue(item.getTargetValue());
            quota.setSort(sort++);
            quotaMapper.insert(quota);
        }
        return assessment.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitSelfScore(AssessmentScoreReqVO reqVO) {
        AssessmentDetailVO detail = getDetail(reqVO.getAssessmentId());
        PerformanceAssessmentDO assessment = detail.getAssessment();
        if (assessment.getStatus() != 0 && assessment.getStatus() != 1) {
            throw new ServiceException(CommonResultCode.ASSESSMENT_STATUS_ERROR, "当前状态不允许提交自评");
        }
        Map<Long, BigDecimal> scoreMap = toScoreMap(reqVO);
        BigDecimal weighted = writeScores(detail.getQuotas(), scoreMap, true);

        PerformanceAssessmentDO update = new PerformanceAssessmentDO();
        update.setId(assessment.getId());
        update.setStatus(1);
        update.setSelfScore(weighted);
        update.setSubmitTime(LocalDateTime.now());
        update.setComment(reqVO.getComment());
        assessmentMapper.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    public void review(AssessmentScoreReqVO reqVO) {
        AssessmentDetailVO detail = getDetail(reqVO.getAssessmentId());
        PerformanceAssessmentDO assessment = detail.getAssessment();
        if (assessment.getStatus() != 1) {
            throw new ServiceException(CommonResultCode.ASSESSMENT_STATUS_ERROR, "该考核单尚未提交自评，不能复核");
        }
        Map<Long, BigDecimal> scoreMap = toScoreMap(reqVO);
        BigDecimal weighted = writeScores(detail.getQuotas(), scoreMap, false);

        PerformanceAssessmentDO update = new PerformanceAssessmentDO();
        update.setId(assessment.getId());
        update.setStatus(2);
        update.setReviewerScore(weighted);
        update.setFinalScore(weighted);
        update.setComment(reqVO.getComment());
        assessmentMapper.updateById(update);
    }

    public AssessmentDetailVO getDetail(Long id) {
        PerformanceAssessmentDO assessment = assessmentMapper.selectById(id);
        if (assessment == null) {
            throw new ServiceException(CommonResultCode.ASSESSMENT_NOT_EXISTS, "考核单不存在");
        }
        List<PerformanceQuotaDO> quotas = quotaMapper.selectList(new LambdaQueryWrapper<PerformanceQuotaDO>()
                .eq(PerformanceQuotaDO::getAssessmentId, id)
                .orderByAsc(PerformanceQuotaDO::getSort));
        return new AssessmentDetailVO(assessment, quotas);
    }

    public PageResult<PerformanceAssessmentDO> page(PageParam pageParam, Long employeeId, Integer assessYear) {
        LambdaQueryWrapper<PerformanceAssessmentDO> wrapper = new LambdaQueryWrapper<PerformanceAssessmentDO>()
                .eq(employeeId != null, PerformanceAssessmentDO::getEmployeeId, employeeId)
                .eq(assessYear != null, PerformanceAssessmentDO::getAssessYear, assessYear)
                .orderByDesc(PerformanceAssessmentDO::getId);
        Page<PerformanceAssessmentDO> page = assessmentMapper.selectPage(pageParam.toPage(), wrapper);
        return PageResult.of(page);
    }

    /**
     * 写入指标得分并返回加权总分。
     *
     * @param self true 写自评列，false 写复核列
     */
    private BigDecimal writeScores(List<PerformanceQuotaDO> quotas, Map<Long, BigDecimal> scoreMap, boolean self) {
        BigDecimal weighted = BigDecimal.ZERO;
        for (PerformanceQuotaDO quota : quotas) {
            BigDecimal score = scoreMap.get(quota.getId());
            if (score == null) {
                throw new ServiceException(CommonResultCode.BAD_REQUEST, "指标「" + quota.getName() + "」未打分");
            }
            PerformanceQuotaDO update = new PerformanceQuotaDO();
            update.setId(quota.getId());
            if (self) {
                update.setSelfScore(score);
            } else {
                update.setReviewerScore(score);
                update.setFinalScore(score);
            }
            quotaMapper.updateById(update);
            weighted = weighted.add(quota.getWeight().multiply(score).divide(ONE_HUNDRED, 4, RoundingMode.HALF_UP));
        }
        return weighted.setScale(2, RoundingMode.HALF_UP);
    }

    private Map<Long, BigDecimal> toScoreMap(AssessmentScoreReqVO reqVO) {
        return reqVO.getQuotas().stream()
                .collect(Collectors.toMap(AssessmentScoreReqVO.QuotaScoreItem::getQuotaId,
                        AssessmentScoreReqVO.QuotaScoreItem::getScore,
                        (left, right) -> right));
    }
}
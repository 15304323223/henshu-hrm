package cn.hengshu.hrm.framework.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * 分页返回结构。
 */
@Data
public class PageResult<T> implements Serializable {

    private List<T> list;
    private long total;

    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setList(Collections.emptyList());
        result.setTotal(0);
        return result;
    }

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setList(page.getRecords());
        result.setTotal(page.getTotal());
        return result;
    }

    /**
     * 分页结果转换：DO 分页 -> VO 分页
     */
    public static <DO, VO> PageResult<VO> of(IPage<DO> page, Function<DO, VO> converter) {
        PageResult<VO> result = new PageResult<>();
        result.setList(page.getRecords().stream().map(converter).toList());
        result.setTotal(page.getTotal());
        return result;
    }
}
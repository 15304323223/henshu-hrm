package cn.hengshu.hrm.framework.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;

/**
 * 分页入参基类。pageSize 做上限保护，避免前端传 100000 把库拖死。
 */
@Data
public class PageParam implements Serializable {

    private static final int MAX_PAGE_SIZE = 100;

    private Integer pageNo = 1;
    private Integer pageSize = 10;

    public <T> Page<T> toPage() {
        int no = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);
        return new Page<>(no, size);
    }
}
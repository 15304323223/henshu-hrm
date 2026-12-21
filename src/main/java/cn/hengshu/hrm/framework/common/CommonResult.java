package cn.hengshu.hrm.framework.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结构。所有 HTTP 接口都返回它，前端只需判断 code == 0。
 */
@Data
public class CommonResult<T> implements Serializable {

    public static final int CODE_SUCCESS = 0;
    public static final int CODE_BAD_REQUEST = 400;
    public static final int CODE_UNAUTHORIZED = 401;
    public static final int CODE_NOT_FOUND = 404;
    public static final int CODE_ERROR = 500;

    private int code;
    private String msg;
    private T data;

    public static <T> CommonResult<T> success(T data) {
        CommonResult<T> result = new CommonResult<>();
        result.setCode(CODE_SUCCESS);
        result.setMsg("ok");
        result.setData(data);
        return result;
    }

    public static <T> CommonResult<T> success() {
        return success(null);
    }

    public static <T> CommonResult<T> error(int code, String msg) {
        CommonResult<T> result = new CommonResult<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
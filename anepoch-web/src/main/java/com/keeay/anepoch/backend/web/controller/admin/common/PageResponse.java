package com.keeay.anepoch.backend.web.controller.admin.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 前端分页响应结构：{ list, total }
 *
 * @author pany
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页数据
     */
    private List<T> list;

    /**
     * 总条数
     */
    private Long total;

    public static <T> PageResponse<T> of(List<T> list, Long total) {
        return new PageResponse<>(list, total);
    }
}

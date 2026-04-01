package com.mysoft.platform.query;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class PageObject<T> {

    /**
     * 总页数
     */
    private Integer pageTotal;

    /**
     * 当前页码
     */
    private Integer pageIndex;

    /**
     * 每页显示记录数
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页数据
     */
    private List<T> data;

    /**
     * 用于额外数据返回，正常分页数据应该放到data
     */
    private Object extra;

    /**
     * 私有构造函数，防止外部直接创建对象
     */
    private PageObject() {
    }

    public static <T> PageObject<T> empty() {
        return new PageObject<>();
    }

    public static <T> PageObject<T> convert(Page<T> page) {
        return PageObject.<T>empty()
                .setPageTotal(page.getTotalPages())
                .setPageIndex(page.getNumber() + 1)
                .setPageSize(page.getSize())
                .setTotal(page.getTotalElements())
                .setData(page.getContent());
    }

    public static <T> PageObject<T> source(Page<?> page) {
        return PageObject.<T>empty()
                .setPageTotal(page.getTotalPages())
                .setPageIndex(page.getNumber() + 1)
                .setPageSize(page.getSize())
                .setTotal(page.getTotalElements());
    }

    public PageObject<T> setPageTotal(Integer pageTotal) {
        this.pageTotal = pageTotal;
        return this;
    }

    public PageObject<T> setPageIndex(Integer pageIndex) {
        this.pageIndex = pageIndex;
        return this;
    }

    public PageObject<T> setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public PageObject<T> setTotal(Long total) {
        this.total = total;
        return this;
    }

    public PageObject<T> setData(List<T> data) {
        this.data = data;
        return this;
    }

    public PageObject<T> setExtra(Object extra) {
        this.extra = extra;
        return this;
    }

}

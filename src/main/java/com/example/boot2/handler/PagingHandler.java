package com.example.boot2.handler;

import com.example.boot2.dto.BoardDTO;
import lombok.Getter;
import lombok.ToString;
import org.springframework.data.domain.Page;

import java.util.List;


@ToString
@Getter
public class PagingHandler {
    private int startPage;
    private int endPage;
    private int totalPage;
    private long totalElement;
    private int pageNo;
    private boolean prev, next;

    private List<BoardDTO> list;

    private String type;
    private String keyword;

    public PagingHandler(Page<BoardDTO> list, int pageNo){
        this.list = list.getContent();
        this.pageNo = pageNo;
        this.totalPage = list.getTotalPages();
        this.totalElement = list.getTotalElements();

        this.endPage = (int)Math.ceil(this.pageNo / 10.0)*10;
        this.startPage = this.endPage - 9;

        this.endPage = (this.endPage > this.totalPage) ? totalPage : endPage;

        this.prev = startPage > 1;
        this.next = endPage < totalPage;
    }

    public PagingHandler(Page<BoardDTO> list, int pageNo, String type, String keyword){
        this(list,pageNo);
        this.type = type;
        this.keyword = keyword;
    }

}

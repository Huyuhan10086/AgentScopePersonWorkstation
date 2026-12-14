package com.woniuxy.controller;

import com.woniuxy.entity.dto.InterviewDTO;
import com.woniuxy.entity.vo.InterviewVO;
import com.woniuxy.entity.vo.RoomVO;
import com.woniuxy.entity.vo.RoomPage;
import com.woniuxy.service.InterviewService;
import com.woniuxy.utils.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/create")
    public R<InterviewVO> create(@RequestBody InterviewDTO dto) {
        return R.success(interviewService.create(dto));
    }

    @GetMapping("/mine")
    public R<List<InterviewVO>> mine() {
        return R.success(interviewService.mine());
    }

    @GetMapping("/mine/page")
    public R<RoomPage> minePage(InterviewDTO dto) {
        // GET 查询参数直接绑定 DTO，不加 @RequestBody
        return R.success(interviewService.minePage(dto));
    }

    @GetMapping("/{id}")
    public R<RoomVO> getRoom(@PathVariable("id") String id) {
        return R.success(interviewService.getRoom(id));
    }

    @PutMapping("/{id}")
    public R<InterviewVO> update(
            @PathVariable("id") String id, @RequestBody InterviewDTO dto) {
        return R.success(interviewService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable("id") String id) {
        interviewService.delete(id);
        return R.success(null);
    }
}

package com.woniuxy.service.impl;

import com.woniuxy.entity.InterviewPO;
import com.woniuxy.entity.dto.InterviewDTO;
import com.woniuxy.entity.vo.InterviewVO;
import com.woniuxy.entity.vo.RoomVO;
import com.woniuxy.entity.vo.RoomPage;
import com.woniuxy.exceptions.GlobalException;
import com.woniuxy.mapper.InterviewMapper;
import com.woniuxy.service.InterviewService;
import com.woniuxy.utils.UserContent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {
    private final InterviewMapper interviewMapper;

    /* 添加 */
    @Override
    public InterviewVO create(InterviewDTO dto) {
        if (dto.getInterviewType() == null || dto.getInterviewType().isBlank()) {
            throw new GlobalException("请输入面试方向");
        }
                InterviewPO po = new InterviewPO();
                po.setInterviewType(dto.getInterviewType().trim());
                po.setQuestionId(dto.getQuestionId());
                po.setCreator(UserContent.getUserIdHolder());
                po.setUpdater(UserContent.getUserIdHolder());
                po.setCreateTime(LocalDateTime.now());
                po.setUpdateTime(po.getCreateTime());
        InterviewPO saved = interviewMapper.save(po);
        return InterviewVO.po2Vo(saved);
    }

    /* 查询*/
    @Override
    public List<InterviewVO> mine() {
        List<InterviewPO> list = interviewMapper.findAllByCreatorOrderByCreateTimeDescIdDesc(
                UserContent.getUserIdHolder());
        List<InterviewVO> result = new ArrayList<>();
                for (InterviewPO po : list) {
                    result.add(InterviewVO.po2Vo(po));
                }
        return result;
    }

    /* 分页查询 */
    @Override
    public RoomPage minePage(InterviewDTO dto) {
        if (dto.getPage() == null || dto.getPage() < 0 ||
                dto.getSize() == null || dto.getSize() < 1 || dto.getSize() > 100) {
            throw new GlobalException("分页参数不正确");
        }
        String keyword = dto.getKeyword() == null ? "" : dto.getKeyword().trim();
        PageRequest pageRequest = PageRequest.of(dto.getPage(), dto.getSize(),
                Sort.by(Sort.Direction.DESC, "createTime", "id"));
                List<InterviewPO> list = interviewMapper.findAllByCreatorAndInterviewTypeContaining(
                    UserContent.getUserIdHolder(), keyword, pageRequest);
                List<InterviewVO> content = new ArrayList<>();
                    for (InterviewPO po : list) {
                        content.add(InterviewVO.po2Vo(po));
                    }
            long total = interviewMapper.countByCreatorAndInterviewTypeContaining(
                UserContent.getUserIdHolder(), keyword);
                RoomPage result = new RoomPage();
                    result.setContent(content);
                    result.setTotalElements(total);
                    result.setTotalPages(total / dto.getSize() + (total % dto.getSize() == 0 ? 0 : 1));
                return result;
    }

    /* 房间详情 */
    @Override
    public RoomVO getRoom(String id) {
        InterviewPO po = findRoom(id);
        if (!"READY".equals(po.getStatus())) {
            throw new GlobalException("当前阶段仅支持待开始的房间");
        }
        RoomVO room = new RoomVO();
        room.setInterview(InterviewVO.po2Vo(po));
        room.setRounds(new ArrayList<>());
        return room;
    }

    /* 修改 */
    @Override
    public InterviewVO update(String id, InterviewDTO dto) {
        InterviewPO po = findRoom(id);
        if (!"READY".equals(po.getStatus())) {
            throw new GlobalException("房间开始后不能修改");
        }
        if (dto.getInterviewType() == null || dto.getInterviewType().isBlank()) {
            throw new GlobalException("请输入面试方向");
        }
            po.setInterviewType(dto.getInterviewType().trim());
            po.setUpdater(UserContent.getUserIdHolder());
            po.setUpdateTime(LocalDateTime.now());
        return InterviewVO.po2Vo(interviewMapper.save(po));
    }

    /* 删除 */
    @Override
    public void delete(String id) {
        InterviewPO po = findRoom(id);
        if (!"READY".equals(po.getStatus())) {
            throw new GlobalException("房间开始后不能删除");
        }
        interviewMapper.deleteById(id);
    }

    private InterviewPO findRoom(String id) {
        Optional<InterviewPO> po = interviewMapper.findOneByIdAndCreator(
                id, UserContent.getUserIdHolder());
        if (po.isEmpty()) {
            throw new GlobalException("当前房间不存在");
        }
        return po.get();
    }
}

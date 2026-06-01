package com.dormitory.service;

import com.dormitory.mapper.*;
import com.dormitory.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DormSelectionService {

    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final DormBatchMapper dormBatchMapper;
    private final QuestionnaireMapper questionnaireMapper;
    private final QuestionOptionMapper questionOptionMapper;
    private final StudentAnswerMapper studentAnswerMapper;
    private final AllocationResultMapper allocationResultMapper;
    private final MatchingService matchingService;

    public DormSelectionService(UserMapper userMapper, StudentMapper studentMapper,
                                DormBatchMapper dormBatchMapper, QuestionnaireMapper questionnaireMapper,
                                QuestionOptionMapper questionOptionMapper, StudentAnswerMapper studentAnswerMapper,
                                AllocationResultMapper allocationResultMapper,
                                MatchingService matchingService) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.dormBatchMapper = dormBatchMapper;
        this.questionnaireMapper = questionnaireMapper;
        this.questionOptionMapper = questionOptionMapper;
        this.studentAnswerMapper = studentAnswerMapper;
        this.allocationResultMapper = allocationResultMapper;
        this.matchingService = matchingService;
    }

    public Map<String, Object> mySurvey(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Student student = studentMapper.findByUserId(user.getId());
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }

        Map<String, Object> studentData = new HashMap<>();
        studentData.put("dormBatchId", student.getDormBatchId());

        Map<String, Object> result = new HashMap<>();
        result.put("student", studentData);

        if (student.getDormBatchId() == null) {
            result.put("batch", null);
            result.put("questions", Collections.emptyList());
            return result;
        }

        DormBatch batch = dormBatchMapper.findById(student.getDormBatchId());
        if (batch == null) {
            throw new RuntimeException("选宿批次不存在");
        }

        Map<String, Object> batchData = new HashMap<>();
        batchData.put("id", batch.getId());
        batchData.put("name", batch.getName());
        batchData.put("startTime", batch.getStartTime() != null ? batch.getStartTime().toString() : null);
        batchData.put("endTime", batch.getEndTime() != null ? batch.getEndTime().toString() : null);
        batchData.put("confirmDeadline", batch.getConfirmDeadline() != null ? batch.getConfirmDeadline().toString() : null);
        batchData.put("matchStatus", batch.getMatchStatus());
        result.put("batch", batchData);

        // 批次不同阶段返回不同数据
        if ("confirming".equals(batch.getMatchStatus()) || "finished".equals(batch.getMatchStatus())) {
            // 返回分配结果
            AllocationResult allocation = allocationResultMapper.findByStudentIdAndBatchId(student.getId(), batch.getId());
            Map<String, Object> allocationData = null;
            if (allocation != null) {
                allocationData = new HashMap<>();
                allocationData.put("id", allocation.getId());
                allocationData.put("roomNumber", allocation.getRoomNumber());
                allocationData.put("bedNumber", allocation.getBedNumber());
                allocationData.put("matchScore", allocation.getMatchScore());
                allocationData.put("status", allocation.getStatus());
                allocationData.put("roommateGroupId", allocation.getRoommateGroupId());
            }
            result.put("allocation", allocationData);
            result.put("questions", Collections.emptyList());

            // 检查是否已重新匹配过
            int reallocated = countReallocations(allocation);
            batchData.put("reallocationUsed", reallocated);
        } else {
            // running 阶段返回问卷
            List<StudentAnswer> existingAnswers = studentAnswerMapper.findByStudentId(student.getId());
            studentData.put("hasSubmitted", !existingAnswers.isEmpty());

            Set<Long> answeredOptionIds = existingAnswers.stream()
                    .map(StudentAnswer::getOptionId)
                    .collect(Collectors.toSet());

            List<Questionnaire> questions = questionnaireMapper.findByIsActive(1);
            List<Map<String, Object>> questionList = new ArrayList<>();

            for (Questionnaire q : questions) {
                Map<String, Object> qData = new HashMap<>();
                qData.put("id", q.getId());
                qData.put("questionText", q.getQuestionText());
                qData.put("questionType", q.getQuestionType());
                qData.put("isRequired", q.getIsRequired());

                List<QuestionOption> options = questionOptionMapper.findByQId(q.getId());
                List<Map<String, Object>> optionList = new ArrayList<>();
                for (QuestionOption opt : options) {
                    Map<String, Object> optData = new HashMap<>();
                    optData.put("id", opt.getId());
                    optData.put("optionText", opt.getOptionText());
                    optData.put("selected", answeredOptionIds.contains(opt.getId()));
                    optionList.add(optData);
                }
                qData.put("options", optionList);
                questionList.add(qData);
            }
            result.put("questions", questionList);
            result.put("allocation", null);
        }

        return result;
    }

    @Transactional
    public Map<String, Object> submitAnswers(String username, List<AnswerItem> answers) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Student student = studentMapper.findByUserId(user.getId());
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }

        if (student.getDormBatchId() == null) {
            throw new RuntimeException("暂未分配选宿批次");
        }

        DormBatch batch = dormBatchMapper.findById(student.getDormBatchId());
        if (batch == null) {
            throw new RuntimeException("选宿批次不存在");
        }

        if (!"running".equals(batch.getMatchStatus())) {
            throw new RuntimeException("当前批次未开放问卷");
        }

        LocalDateTime now = LocalDateTime.now();
        if (batch.getStartTime() != null && now.isBefore(batch.getStartTime())) {
            throw new RuntimeException("问卷尚未开放");
        }
        if (batch.getEndTime() != null && now.isAfter(batch.getEndTime())) {
            throw new RuntimeException("问卷已截止");
        }

        List<Questionnaire> activeQuestions = questionnaireMapper.findByIsActive(1);
        Set<Long> activeQIds = activeQuestions.stream()
                .map(Questionnaire::getId)
                .collect(Collectors.toSet());

        Set<Long> requiredQIds = activeQuestions.stream()
                .filter(q -> q.getIsRequired() == 1)
                .map(Questionnaire::getId)
                .collect(Collectors.toSet());

        Set<Long> submittedQIds = answers.stream()
                .map(AnswerItem::getQId)
                .collect(Collectors.toSet());

        for (Long requiredQId : requiredQIds) {
            if (!submittedQIds.contains(requiredQId)) {
                throw new RuntimeException("请回答所有必答题目");
            }
        }

        for (AnswerItem item : answers) {
            if (!activeQIds.contains(item.getQId())) {
                throw new RuntimeException("题目 " + item.getQId() + " 不存在或已停用");
            }
            QuestionOption option = questionOptionMapper.findById(item.getOptionId());
            if (option == null || !option.getQId().equals(item.getQId())) {
                throw new RuntimeException("选项 " + item.getOptionId() + " 不属于题目 " + item.getQId());
            }
        }

        studentAnswerMapper.deleteByStudentId(student.getId());

        for (AnswerItem item : answers) {
            StudentAnswer answer = new StudentAnswer();
            answer.setStudentId(student.getId());
            answer.setQId(item.getQId());
            answer.setOptionId(item.getOptionId());
            studentAnswerMapper.insert(answer);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("submitTime", LocalDateTime.now().toString());
        return response;
    }

    @Transactional
    public Map<String, Object> confirmAllocation(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        if (student.getDormBatchId() == null) {
            throw new RuntimeException("暂未分配选宿批次");
        }
        DormBatch batch = dormBatchMapper.findById(student.getDormBatchId());
        if (batch == null) {
            throw new RuntimeException("选宿批次不存在");
        }
        if (!"confirming".equals(batch.getMatchStatus())) {
            throw new RuntimeException("当前批次不在确认阶段");
        }

        AllocationResult allocation = allocationResultMapper.findByStudentIdAndBatchId(student.getId(), batch.getId());
        if (allocation == null) {
            throw new RuntimeException("暂无分配结果");
        }

        allocationResultMapper.updateStatus(allocation.getId(), "confirmed");
        updateStudentRoom(student, allocation);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "确认成功");
        return result;
    }

    @Transactional
    public Map<String, Object> requestReallocation(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        Student student = studentMapper.findByUserId(user.getId());
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        if (student.getDormBatchId() == null) {
            throw new RuntimeException("暂未分配选宿批次");
        }
        DormBatch batch = dormBatchMapper.findById(student.getDormBatchId());
        if (batch == null) {
            throw new RuntimeException("选宿批次不存在");
        }
        if (!"confirming".equals(batch.getMatchStatus())) {
            throw new RuntimeException("当前批次不在确认阶段");
        }

        AllocationResult allocation = allocationResultMapper.findByStudentIdAndBatchId(student.getId(), batch.getId());
        if (allocation == null) {
            throw new RuntimeException("暂无分配结果");
        }
        if (!"recommended".equals(allocation.getStatus())) {
            throw new RuntimeException("当前状态不允许重新匹配");
        }

        int reallocated = countReallocations(allocation);
        if (reallocated >= (batch.getMaxReallocation() != null ? batch.getMaxReallocation() : 1)) {
            throw new RuntimeException("已超出重新匹配次数限制");
        }

        try {
            matchingService.rematchStudent(student.getId(), batch.getId());
        } catch (RuntimeException e) {
            throw new RuntimeException("重新匹配失败: " + e.getMessage());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("message", "已申请重新匹配，请等待新结果");
        return result;
    }

    private int countReallocations(AllocationResult current) {
        if (current == null) return 0;
        List<AllocationResult> history = allocationResultMapper.findByStudentId(current.getStudentId());
        // 第一条是初始分配，之后每多一条就是一次重新匹配
        return Math.max(0, history.size() - 1);
    }

    private void updateStudentRoom(Student student, AllocationResult allocation) {
        student.setRoomId(allocation.getRoomId());
        student.setBedNumber(allocation.getBedNumber());
        student.setCheckInDate(LocalDateTime.now());
        studentMapper.update(student);
    }

    public static class AnswerItem {
        private Long qId;
        private Long optionId;

        public Long getQId() { return qId; }
        public void setQId(Long qId) { this.qId = qId; }
        public Long getOptionId() { return optionId; }
        public void setOptionId(Long optionId) { this.optionId = optionId; }
    }
}

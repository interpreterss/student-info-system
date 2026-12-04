package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.CourseSelection;
import com.example.sms.entity.Score;
import com.example.sms.mapper.ScoreMapper;
import com.example.sms.mapper.SelectionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScoreService {

    private final ScoreMapper scoreMapper;
    private final SelectionMapper selectionMapper;

    public ScoreService(ScoreMapper scoreMapper, SelectionMapper selectionMapper) {
        this.scoreMapper = scoreMapper;
        this.selectionMapper = selectionMapper;
    }

    public PageResult<Score> page(String keyword, Long courseId, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<Score> list = scoreMapper.list(keyword, courseId, offset, pageSize);
        long total = scoreMapper.count(keyword, courseId);
        return new PageResult<Score>(list, total, pageNum, pageSize);
    }

    public List<Score> listByStudent(Long studentId) {
        return scoreMapper.listByStudent(studentId);
    }

    public List<Score> buildInputList(Long courseId) {
        List<CourseSelection> selections = selectionMapper.listByCourse(courseId);
        List<Score> result = new ArrayList<Score>();
        for (CourseSelection selection : selections) {
            Score score = new Score();
            score.setStudentId(selection.getStudentId());
            score.setCourseId(courseId);
            score.setStudentNo(selection.getStudentNo());
            score.setStudentName(selection.getStudentName());
            score.setClassName(selection.getClassName());
            Score exists = scoreMapper.findByStudentAndCourse(selection.getStudentId(), courseId);
            if (exists != null) {
                score.setId(exists.getId());
                score.setUsualScore(exists.getUsualScore());
                score.setExamScore(exists.getExamScore());
                score.setTotalScore(exists.getTotalScore());
            }
            result.add(score);
        }
        return result;
    }

    @Transactional
    public void saveBatch(Long courseId, Long[] studentIds, BigDecimal[] usualScores, BigDecimal[] examScores) {
        if (courseId == null || studentIds == null || studentIds.length == 0) {
            throw new BusinessException("没有可保存的成绩数据");
        }
        for (int i = 0; i < studentIds.length; i++) {
            BigDecimal usual = getValue(usualScores, i);
            BigDecimal exam = getValue(examScores, i);
            if (usual == null && exam == null) {
                continue;
            }
            usual = usual == null ? BigDecimal.ZERO : usual;
            exam = exam == null ? BigDecimal.ZERO : exam;
            if (usual.doubleValue() < 0 || usual.doubleValue() > 100 || exam.doubleValue() < 0 || exam.doubleValue() > 100) {
                throw new BusinessException("成绩必须在 0—100 之间");
            }
            BigDecimal total = usual.multiply(new BigDecimal("0.3"))
                    .add(exam.multiply(new BigDecimal("0.7")))
                    .setScale(1, RoundingMode.HALF_UP);
            Score exists = scoreMapper.findByStudentAndCourse(studentIds[i], courseId);
            if (exists == null) {
                Score score = new Score();
                score.setStudentId(studentIds[i]);
                score.setCourseId(courseId);
                score.setUsualScore(usual);
                score.setExamScore(exam);
                score.setTotalScore(total);
                scoreMapper.insert(score);
            } else {
                exists.setUsualScore(usual);
                exists.setExamScore(exam);
                exists.setTotalScore(total);
                scoreMapper.update(exists);
            }
        }
    }

    private BigDecimal getValue(BigDecimal[] values, int index) {
        if (values == null || index >= values.length) {
            return null;
        }
        return values[index];
    }

    public Score getByStudentAndCourse(Long studentId, Long courseId) {
        return scoreMapper.findByStudentAndCourse(studentId, courseId);
    }

    public void delete(Long id) {
        scoreMapper.deleteById(id);
    }

    public long countAll() {
        return scoreMapper.countAll();
    }

    public Double passRate() {
        Double rate = scoreMapper.passRate();
        return rate == null ? 0.0 : rate;
    }

    public Double avgScore() {
        Double avg = scoreMapper.avgScore();
        return avg == null ? 0.0 : avg;
    }
}
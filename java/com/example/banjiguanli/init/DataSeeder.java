package com.example.banjiguanli.init;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.entity.ClassInfo;
import com.example.banjiguanli.entity.Course;
import com.example.banjiguanli.entity.Score;
import com.example.banjiguanli.entity.Student;
import com.example.banjiguanli.entity.SysUser;
import com.example.banjiguanli.entity.Term;
import com.example.banjiguanli.mapper.ClassInfoMapper;
import com.example.banjiguanli.mapper.CourseMapper;
import com.example.banjiguanli.mapper.ScoreMapper;
import com.example.banjiguanli.mapper.StudentMapper;
import com.example.banjiguanli.mapper.SysUserMapper;
import com.example.banjiguanli.mapper.TermMapper;
import com.example.banjiguanli.util.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final String[] NAMES = {
            "刘东", "陈雨桐", "王梓涵", "李昊然", "张一鸣", "赵子轩", "周芷若",
            "吴宇轩", "徐嘉怡", "孙浩然", "马晓彤", "朱文博", "胡佳琪", "郭子豪",
            "何雨欣", "高梓萱", "林俊杰", "罗嘉欣", "郑凯文", "梁诗涵", "谢志强",
            "唐欣怡", "许明轩", "邓雅静", "冯浩然", "曾静怡", "彭宇航", "萧晨曦",
            "蒋文静", "韩雨泽", "沈佳慧", "秦子涵", "尤俊杰", "陶欣然", "姜昊",
            "戚梦洁", "邹佳明", "柏思远", "水静怡", "窦文涛", "章佳琪", "龚子怡"
    };

    private static final Set<String> FEMALE = Set.of(
            "陈雨桐", "周芷若", "徐嘉怡", "马晓彤", "胡佳琪", "何雨欣", "高梓萱", "罗嘉欣",
            "梁诗涵", "唐欣怡", "邓雅静", "曾静怡", "萧晨曦", "蒋文静", "沈佳慧", "秦子涵",
            "陶欣然", "戚梦洁", "水静怡", "章佳琪", "龚子怡"
    );

    private static final String[][] TERM1_COURSES = {
            {"MATH101", "高等数学(一)", "5.0"},
            {"ENG101", "大学英语(一)", "4.0"},
            {"CS101", "程序设计基础", "4.0"},
            {"PHY101", "大学物理", "3.0"},
            {"PE101", "体育(一)", "2.0"},
            {"IDE101", "思想道德与法治", "3.0"}
    };

    private static final String[][] TERM2_COURSES = {
            {"MATH102", "高等数学(二)", "5.0"},
            {"ENG102", "大学英语(二)", "4.0"},
            {"CS102", "Java程序设计", "4.0"},
            {"CS201", "数据结构", "4.0"},
            {"PE102", "体育(二)", "2.0"},
            {"MATH201", "线性代数", "3.0"}
    };

    private static final String[][] TERM3_COURSES = {
            {"CS301", "计算机网络", "4.0"},
            {"CS302", "操作系统", "4.0"},
            {"CS303", "数据库原理", "4.0"},
            {"CS304", "软件工程", "3.0"},
            {"PE201", "体育(三)", "2.0"},
            {"POL201", "形势与政策", "1.0"}
    };

    private final SysUserMapper userMapper;
    private final ClassInfoMapper classMapper;
    private final StudentMapper studentMapper;
    private final TermMapper termMapper;
    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        if (userMapper.selectCount(null) > 0) {
            log.info("检测到已有数据，跳过演示数据初始化");
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        String encoded = passwordEncoder.encode("123456");

        ClassInfo clazz = new ClassInfo();
        clazz.setClassCode("4A");
        clazz.setClassName("2024级计算机科学与技术4A班");
        clazz.setCollege("计算机学院");
        clazz.setMajor("计算机科学与技术");
        clazz.setGradeYear(2024);
        clazz.setHeadTeacher("王建国");
        clazz.setCreatedAt(now);
        clazz.setUpdatedAt(now);
        classMapper.insert(clazz);

        SysUser teacher = buildUser("teacher", encoded, "王建国", Constants.ROLE_TEACHER, null, now);
        userMapper.insert(teacher);

        Term term1 = buildTerm("2025-2026-1", "2025-2026学年第一学期",
                LocalDate.of(2025, 9, 1), LocalDate.of(2026, 1, 16), 0);
        Term term2 = buildTerm("2025-2026-2", "2025-2026学年第二学期",
                LocalDate.of(2026, 2, 23), LocalDate.of(2026, 7, 3), 0);
        Term term3 = buildTerm("2026-2027-1", "2026-2027学年第一学期",
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 15), 1);
        termMapper.insert(term1);
        termMapper.insert(term2);
        termMapper.insert(term3);

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < NAMES.length; i++) {
            String name = NAMES[i];
            String sno = String.format("20241010%03d", i + 1);
            Student student = new Student();
            student.setSno(sno);
            student.setName(name);
            student.setGender(FEMALE.contains(name) ? "女" : "男");
            student.setClassId(clazz.getId());
            student.setPhone("138" + String.format("%08d", 20000000 + i * 137));
            student.setEmail(sno + "@stu.example.edu.cn");
            student.setEnrollYear(2024);
            student.setStatus(1);
            student.setCreatedAt(now);
            student.setUpdatedAt(now);
            studentMapper.insert(student);
            students.add(student);

            userMapper.insert(buildUser(sno, encoded, name, Constants.ROLE_STUDENT, student.getId(), now));
        }

        List<Course> term1Courses = buildCourses(TERM1_COURSES, teacher.getId(), clazz.getId(), term1.getId(), now);
        List<Course> term2Courses = buildCourses(TERM2_COURSES, teacher.getId(), clazz.getId(), term2.getId(), now);
        List<Course> term3Courses = buildCourses(TERM3_COURSES, teacher.getId(), clazz.getId(), term3.getId(), now);

        Random random = new Random(20261103L);
        double[] ability = buildAbility(random);

        seedScores(students, term1Courses, ability, random, now, teacher.getId(), Constants.STATUS_SUBMITTED);
        seedScores(students, term2Courses, ability, random, now, teacher.getId(), Constants.STATUS_SUBMITTED);
        for (int i = 0; i < term3Courses.size(); i++) {
            if (i < 3) {
                seedScores(students, List.of(term3Courses.get(i)), ability, random, now,
                        teacher.getId(), Constants.STATUS_SUBMITTED);
            } else if (i == 3) {
                seedScores(students, List.of(term3Courses.get(i)), ability, random, now,
                        teacher.getId(), Constants.STATUS_DRAFT);
            }
        }

        log.info("演示数据初始化完成：班级 1 个、学生 {} 人、学期 3 个、课程 {} 门", students.size(),
                term1Courses.size() + term2Courses.size() + term3Courses.size());
    }

    private SysUser buildUser(String username, String encodedPassword, String realName, String role,
                              Long studentId, LocalDateTime now) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encodedPassword);
        user.setRealName(realName);
        user.setRole(role);
        user.setStudentId(studentId);
        user.setStatus(1);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    private Term buildTerm(String code, String name, LocalDate start, LocalDate end, int current) {
        Term term = new Term();
        term.setTermCode(code);
        term.setTermName(name);
        term.setStartDate(start);
        term.setEndDate(end);
        term.setIsCurrent(current);
        return term;
    }

    private List<Course> buildCourses(String[][] definitions, Long teacherId, Long classId, Long termId,
                                      LocalDateTime now) {
        List<Course> courses = new ArrayList<>();
        for (String[] definition : definitions) {
            Course course = new Course();
            course.setCourseCode(definition[0]);
            course.setCourseName(definition[1]);
            course.setCredit(new BigDecimal(definition[2]));
            course.setTeacherId(teacherId);
            course.setClassId(classId);
            course.setTermId(termId);
            course.setUsualWeight(new BigDecimal("0.30"));
            course.setExamWeight(new BigDecimal("0.70"));
            course.setFullScore(100);
            course.setPassScore(60);
            course.setStatus(1);
            course.setCreatedAt(now);
            course.setUpdatedAt(now);
            courseMapper.insert(course);
            courses.add(course);
        }
        return courses;
    }

    private double[] buildAbility(Random random) {
        double[] ability = new double[NAMES.length];
        for (int i = 0; i < ability.length; i++) {
            double value = 76 + random.nextGaussian() * 8.5;
            if (i == 0) {
                value = 54.5;
            } else if (i == 1) {
                value = 58.0;
            } else if (i == 2) {
                value = 51.0;
            } else if (i == 3) {
                value = 95.5;
            } else if (i == 4) {
                value = 93.0;
            } else if (i == 5) {
                value = 97.0;
            } else if (i == 6) {
                value = 47.0;
            }
            ability[i] = Math.max(40, Math.min(99, value));
        }
        return ability;
    }

    private void seedScores(List<Student> students, List<Course> courses, double[] ability,
                            Random random, LocalDateTime now, Long operatorId, String status) {
        for (Course course : courses) {
            double difficulty = random.nextGaussian() * 3.0;
            for (int i = 0; i < students.size(); i++) {
                double usual = clamp(ability[i] + 5 + random.nextGaussian() * 3.5, 45, 100);
                double exam = clamp(ability[i] + difficulty + random.nextGaussian() * 6, 32, 100);
                BigDecimal usualValue = BigDecimal.valueOf(round1(usual));
                BigDecimal examValue = BigDecimal.valueOf(round1(exam));
                BigDecimal total = ScoreCalculator.calcTotal(usualValue, examValue,
                        course.getUsualWeight(), course.getExamWeight());

                Score score = new Score();
                score.setStudentId(students.get(i).getId());
                score.setCourseId(course.getId());
                score.setUsualScore(usualValue);
                score.setExamScore(examValue);
                score.setTotalScore(total);
                score.setIsPass(ScoreCalculator.isPass(total, course.getPassScore()) ? 1 : 0);
                score.setStatus(status);
                score.setCreatedBy(operatorId);
                score.setCreatedAt(now);
                score.setUpdatedAt(now);
                scoreMapper.insert(score);
            }
        }
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}

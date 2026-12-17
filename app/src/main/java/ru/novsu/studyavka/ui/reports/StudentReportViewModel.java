package ru.novsu.studyavka.ui.reports;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.AttendanceRepository;
import ru.novsu.studyavka.data.repository.ReportRepository;
import ru.novsu.studyavka.data.repository.StudentRepository;
import ru.novsu.studyavka.model.Absence;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.util.Background;

/** Логика экрана «Студент». */
public class StudentReportViewModel extends ViewModel {

    /** Всё, что показывается о студенте. */
    public static class StudentData {
        public Student student;
        public double percent;
        public Summary summary;
        public List<Absence> absences;
        public List<ReportRow> monthly;
    }

    private final StudentRepository students = new StudentRepository();
    private final ReportRepository reports = new ReportRepository();
    private final AttendanceRepository attendance = new AttendanceRepository();

    public final MutableLiveData<Result<StudentData>> data = new MutableLiveData<>();
    public final MutableLiveData<Result<Boolean>> excused = new MutableLiveData<>();

    public void load(int idStudent) {
        Background.run(() -> data.postValue(Result.of(() -> {
            StudentData d = new StudentData();
            d.student = students.get(idStudent);
            if (d.student == null) {
                throw new Exception("Студент не найден");
            }
            d.percent = reports.studentPercent(idStudent);   // функция f_procent_poseshchaemosti
            d.summary = reports.studentSummary(idStudent);
            d.absences = reports.studentAbsences(idStudent); // функция f_propuski_studenta
            d.monthly = reports.studentMonthly(idStudent);
            return d;
        })));
    }

    /** Пропуски за период справки становятся уважительными (процедура p_uvazhitelnaya_prichina). */
    public void excuse(int idStudent, LocalDate from, LocalDate to) {
        Background.run(() -> excused.postValue(Result.of(() -> {
            attendance.excuse(idStudent, from, to);
            return true;
        })));
    }
}

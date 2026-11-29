package uz.arabify.course;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.auth.AuthDtos.UserInfo;
import uz.arabify.auth.CurrentUser;
import uz.arabify.common.ApiException;
import uz.arabify.course.CourseViews.CourseDetail;
import uz.arabify.course.CourseViews.FileLink;
import uz.arabify.course.CourseViews.PurchaseItem;
import uz.arabify.user.User;
import uz.arabify.user.UserRepository;

/** Tizimga kirgan ilova foydalanuvchisi uchun. */
@RestController
@RequestMapping("/api/app")
public class AppController {

    private final CourseService courses;
    private final UserRepository users;

    public AppController(CourseService courses, UserRepository users) {
        this.courses = courses;
        this.users = users;
    }

    @GetMapping("/me")
    public UserInfo me() {
        User user = currentUser();
        return new UserInfo(user.getId(), user.getPhone(), user.getFullName());
    }

    public record UpdateMeRequest(@Size(max = 120) String fullName) {
    }

    @PatchMapping("/me")
    @Transactional
    public UserInfo updateMe(@Valid @RequestBody UpdateMeRequest body) {
        User user = currentUser();
        user.setFullName(body.fullName() == null ? null : body.fullName().trim());
        users.save(user);
        return new UserInfo(user.getId(), user.getPhone(), user.getFullName());
    }

    @GetMapping("/courses/{id}")
    public CourseDetail course(@PathVariable Long id) {
        return courses.detail(id, CurrentUser.userId());
    }

    @PostMapping("/courses/{id}/purchase")
    public PurchaseItem purchase(@PathVariable Long id) {
        return courses.purchase(id, CurrentUser.userId());
    }

    @GetMapping("/purchases")
    public List<PurchaseItem> purchases() {
        return courses.myPurchases(CurrentUser.userId());
    }

    @GetMapping("/lessons/{id}/video")
    public FileLink video(@PathVariable Long id) {
        return courses.lessonVideo(id, CurrentUser.userId());
    }

    @PostMapping("/lessons/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable Long id) {
        courses.completeLesson(id, CurrentUser.userId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/materials/{id}/download")
    public FileLink material(@PathVariable Long id) {
        return courses.materialDownload(id, CurrentUser.userId());
    }

    private User currentUser() {
        return users.findById(CurrentUser.userId()).orElseThrow(() -> ApiException.notFound("Foydalanuvchi topilmadi"));
    }
}

package uz.arabify.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.auth.AuthDtos.RefreshRequest;
import uz.arabify.auth.AuthDtos.StartRequest;
import uz.arabify.auth.AuthDtos.StartResponse;
import uz.arabify.auth.AuthDtos.StatusRequest;
import uz.arabify.auth.AuthDtos.StatusResponse;
import uz.arabify.auth.AuthDtos.TokensResponse;
import uz.arabify.auth.AuthDtos.VerifyRequest;

/** Mobil ilova uchun kirish. Batafsil oqim AuthService da yozilgan. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/start")
    public StartResponse start(@Valid @RequestBody StartRequest body, HttpServletRequest request) {
        return auth.start(body.phone(), request.getRemoteAddr());
    }

    /** Login token so'rov tanasida keladi, URL'da emas, shunda u loglarda qolmaydi. */
    @PostMapping("/status")
    public StatusResponse status(@Valid @RequestBody StatusRequest body) {
        return new StatusResponse(auth.status(body.loginToken()));
    }

    @PostMapping("/verify")
    public TokensResponse verify(@Valid @RequestBody VerifyRequest body) {
        return auth.verify(body.loginToken(), body.code());
    }

    @PostMapping("/refresh")
    public TokensResponse refresh(@Valid @RequestBody RefreshRequest body) {
        return auth.refresh(body.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest body) {
        auth.logout(body.refreshToken());
        return ResponseEntity.noContent().build();
    }
}

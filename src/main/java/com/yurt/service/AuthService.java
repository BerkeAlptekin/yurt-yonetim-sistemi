package com.yurt.service;

import com.yurt.config.SessionManager;
import com.yurt.dao.UserDAO;
import com.yurt.model.AbstractUser;
import com.yurt.model.Ogrenci;
import com.yurt.model.Role;
import com.yurt.model.ScreenType;
import com.yurt.model.YurtPersoneli;
import com.yurt.util.PasswordUtil;

import java.util.Objects;

/**
 * Kimlik doğrulama, oturum yönetimi, şifre değiştirme ve rol bazlı yetkilendirme servisi.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = Objects.requireNonNull(userDAO, "userDAO null olamaz.");
    }

    /**
     * Kullanıcı adı, e-posta, öğrenci numarası veya personel numarası + şifre ile giriş yapar.
     */
    public AbstractUser login(String identifier, String plainPassword) {
        if (identifier == null || identifier.isBlank()) {
            throw new ValidationException("Kullanıcı adı, e-posta veya numara boş bırakılamaz.");
        }
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new ValidationException("Şifre boş bırakılamaz.");
        }

        AbstractUser user = userDAO.findByLoginIdentifier(identifier.trim())
                .orElseThrow(() -> new AuthException("Kullanıcı bilgileri veya şifre hatalı."));

        if (!PasswordUtil.verify(plainPassword, user.getSifre())) {
            throw new AuthException("Kullanıcı bilgileri veya şifre hatalı.");
        }
        if (!user.isAktif()) {
            throw new AuthException("Hesabınız pasif durumdadır. Yurt personeli ile iletişime geçiniz.");
        }

        SessionManager.getInstance().login(user);
        return user;
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }

    public void changeOwnPassword(String currentPassword, String newPassword) {
        AbstractUser currentUser = requireAuthenticated();
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new ValidationException("Mevcut şifre boş bırakılamaz.");
        }
        if (!PasswordUtil.verify(currentPassword, currentUser.getSifre())) {
            throw new ValidationException("Mevcut şifreniz doğrulanamadı.");
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new ValidationException("Yeni şifre en az 6 karakter olmalıdır.");
        }

        String newHash = PasswordUtil.sha256(newPassword.trim());
        userDAO.updatePasswordHash(currentUser.getId(), newHash);
        currentUser.setSifre(newHash);
    }

    public AbstractUser requireAuthenticated() {
        AbstractUser current = SessionManager.getInstance().getCurrentUser();
        if (current == null) {
            throw new AuthorizationException("Bu işlem için önce sisteme giriş yapmalısınız.");
        }
        return current;
    }

    public YurtPersoneli requireStaff() {
        AbstractUser current = requireAuthenticated();
        if (current.getRole() != Role.YURT_PERSONELI || !(current instanceof YurtPersoneli staff)) {
            throw new AuthorizationException("Bu işlem yalnızca yurt personeli yetkisi ile yapılabilir.");
        }
        return staff;
    }

    public Ogrenci requireStudent() {
        AbstractUser current = requireAuthenticated();
        if (current.getRole() != Role.OGRENCI || !(current instanceof Ogrenci student)) {
            throw new AuthorizationException("Bu işlem yalnızca öğrenci hesabı ile yapılabilir.");
        }
        return student;
    }

    public void requireScreenAccess(ScreenType screen) {
        requireAuthenticated();
        if (!SessionManager.getInstance().canAccess(screen)) {
            String screenName = screen == null ? "Bilinmeyen Ekran" : screen.getDisplayName();
            throw new AuthorizationException("Erişim reddedildi: '" + screenName + "' ekranı için yetkiniz yok.");
        }
    }

    public void requireStudentSelfOrStaff(int targetStudentId) {
        AbstractUser current = requireAuthenticated();
        if (current.getRole() == Role.YURT_PERSONELI) {
            return;
        }
        if (current instanceof Ogrenci student && student.getOgrenciId() == targetStudentId) {
            return;
        }
        throw new AuthorizationException("Başka bir öğrencinin özel kayıtlarına erişim yetkiniz yok.");
    }
}

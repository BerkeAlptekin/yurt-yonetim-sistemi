package com.yurt.config;

import com.yurt.model.AbstractUser;
import com.yurt.model.Role;
import com.yurt.model.ScreenType;

/**
 * Singleton Tasarım Deseni:
 * Uygulamada oturum açmış aktif kullanıcıyı ve rol bazlı ekran erişim kontrollerini
 * tek bir merkezi örnek üzerinden yönetir.
 * 2. Kişi ve 3. Kişi modülleri aktif kullanıcı bilgisine bu sınıf üzerinden erişir.
 */
public final class SessionManager {

    private static volatile SessionManager instance;

    private AbstractUser currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    public synchronized void login(AbstractUser user) {
        if (user == null) {
            throw new IllegalArgumentException("Oturum açacak kullanıcı null olamaz.");
        }
        this.currentUser = user;
    }

    public synchronized void logout() {
        this.currentUser = null;
    }

    public synchronized AbstractUser getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    public synchronized boolean canAccess(ScreenType screen) {
        return currentUser != null && currentUser.canAccessScreen(screen);
    }
}

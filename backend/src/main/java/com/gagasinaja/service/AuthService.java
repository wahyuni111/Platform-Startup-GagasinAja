package com.gagasinaja.service;

import com.gagasinaja.dao.UserDAO;
import com.gagasinaja.exception.AuthenticationException;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.Mentor;
import com.gagasinaja.model.Student;
import com.gagasinaja.model.User;
import com.gagasinaja.util.PasswordUtil;
import com.gagasinaja.util.ValidationUtil;
import java.util.List;

/**
 * Service autentikasi, registrasi multi-jenjang (Pelajar/Mahasiswa), dan pengelolaan profil.
 */
// [PBO - SERVICE LAYER & DEPENDENCY]: Menghubungkan Servlet dengan UserDAO dan helper statis (PasswordUtil, ValidationUtil).
public class AuthService {

    // [PBO - ENKAPSULASI & KOMPOSISI/DEPENDENCY]: DAO disembunyikan private final di dalam Service.
    private final UserDAO userDAO = new UserDAO();

    // [PBO - THROWS CUSTOM EXCEPTION]: Melempar error ValidationException / AuthenticationException bila login gagal.
    public User login(String email, String rawPassword) throws ValidationException, AuthenticationException, DatabaseException {
        String cleanEmail = ValidationUtil.requireValidEmail(email); // [PBO - STATIC HELPER]: Panggil method static ValidationUtil.
        String cleanPassword = ValidationUtil.requireNonBlank(rawPassword, "Password");

        User user = userDAO.findByEmail(cleanEmail);
        if (user == null || !user.verifyPassword(cleanPassword)) { // [PBO - FINAL METHOD]: Panggil verifyPassword() di User.
            throw new AuthenticationException("Email atau password salah, atau akun sedang nonaktif.");
        }
        return user;
    }

    public Student registerStudent(String fullName, String email, String rawPassword, String whatsapp,
                                   String educationLevel, String institution)
            throws ValidationException, DatabaseException {
        String cleanName = ValidationUtil.requireNonBlank(fullName, "Nama lengkap");
        String cleanEmail = ValidationUtil.requireValidEmail(email);
        String cleanPass = ValidationUtil.requireNonBlank(rawPassword, "Password");
        if (cleanPass.length() < 6) {
            throw new ValidationException("Password minimal 6 karakter.");
        }
        String cleanWa = ValidationUtil.requireNonBlank(whatsapp, "Nomor WhatsApp");
        String cleanEdu = ValidationUtil.requireNonBlank(educationLevel, "Jenjang pendidikan").toUpperCase();
        if (!"PELAJAR".equals(cleanEdu) && !"MAHASISWA".equals(cleanEdu)) {
            cleanEdu = "MAHASISWA";
        }
        String cleanInst = ValidationUtil.requireNonBlank(institution, "Nama sekolah / universitas");

        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new ValidationException("Email sudah terdaftar. Silakan login atau gunakan email lain.");
        }

        String userId = ValidationUtil.generateId("USR-STD");
        String hash = PasswordUtil.hashPassword(cleanPass);
        Student student = new Student(userId, cleanName, cleanEmail, hash, cleanWa, cleanEdu, cleanInst);
        userDAO.save(student);
        return student;
    }

    public void updateProfile(User user, String fullName, String whatsapp, String educationLevel,
                              String institution, String bio, String expertiseCsv, String newPassword)
            throws ValidationException, DatabaseException {
        user.setFullName(ValidationUtil.requireNonBlank(fullName, "Nama lengkap"));
        user.setPhoneWhatsApp(ValidationUtil.requireNonBlank(whatsapp, "Nomor WhatsApp"));

        if (user instanceof Student) {
            Student s = (Student) user;
            if (educationLevel != null && !educationLevel.trim().isEmpty()) {
                s.setEducationLevel(educationLevel.trim().toUpperCase());
            }
            s.setInstitution(ValidationUtil.requireNonBlank(institution, "Asal sekolah / kampus"));
        } else if (user instanceof Mentor) {
            Mentor m = (Mentor) user;
            m.setBio(bio == null ? "" : bio.trim());
            if (expertiseCsv != null && !expertiseCsv.trim().isEmpty()) {
                for (String tag : expertiseCsv.split(",")) {
                    m.addExpertiseTag(tag);
                }
            }
        }

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (newPassword.trim().length() < 6) {
                throw new ValidationException("Password baru minimal 6 karakter.");
            }
            user.changePassword(newPassword);
        }
        userDAO.update(user);
    }

    public User findById(String userId) throws DatabaseException {
        return userDAO.findById(userId);
    }

    public List<User> findAllUsers() throws DatabaseException {
        return userDAO.findAll();
    }

    public List<Mentor> findAllMentors() throws DatabaseException {
        return userDAO.findAllMentors();
    }

    public void toggleUserActive(String userId, boolean active) throws DatabaseException {
        User u = userDAO.findById(userId);
        if (u != null) {
            u.setActive(active);
            userDAO.update(u);
        }
    }

    public boolean deleteUser(String userId) throws DatabaseException {
        return userDAO.deleteById(userId);
    }
}

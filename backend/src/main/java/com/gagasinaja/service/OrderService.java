package com.gagasinaja.service;

import com.gagasinaja.dao.ChatDAO;
import com.gagasinaja.dao.MentorshipDAO;
import com.gagasinaja.dao.PackageOrderDAO;
import com.gagasinaja.dao.UserDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.ChatMessage;
import com.gagasinaja.model.ChatRoom;
import com.gagasinaja.model.EssayTeam;
import com.gagasinaja.model.MentorshipProgram;
import com.gagasinaja.model.OneOnOnePackage;
import com.gagasinaja.model.Order;
import com.gagasinaja.model.OrderItem;
import com.gagasinaja.model.Payment;
import com.gagasinaja.model.ProofreadingPackage;
import com.gagasinaja.model.RegularBatchPackage;
import com.gagasinaja.model.ServicePackage;
import com.gagasinaja.model.Student;
import com.gagasinaja.model.TimelineMilestone;
import com.gagasinaja.model.User;
import com.gagasinaja.util.ValidationUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service pemesanan multi-paket layanan Gagasin.Aja, validasi foto bukti transfer oleh Admin,
 * serta aktivasi otomatis akses LMS (Kelas, Mentoring, & Room Chat Mentor).
 */
// [PBO - POLYMORPHISM (List<ServicePackage>), OVERLOAD, SYNCHRONIZED & TRANSAKSI]:
// Pusat logika checkout multi-paket dan pembukaan Payment Gate LMS secara aman (thread-safe).
public class OrderService {

    private final PackageOrderDAO orderDAO = new PackageOrderDAO();
    private final MentorshipDAO mentorshipDAO = new MentorshipDAO();
    private final ChatDAO chatDAO = new ChatDAO();
    private final UserDAO userDAO = new UserDAO();

    // [PBO - COLLECTION & POLYMORPHISM]: 1 List<ServicePackage> menampung 3 subclass paket yang berbeda sekaligus.
    public List<ServicePackage> getCatalogPackages() {
        return Arrays.asList(
                new ProofreadingPackage(),
                new RegularBatchPackage(),
                new OneOnOnePackage("INDIVIDU")
        );
    }

    /**
     * Membuat pesanan yang mendukung pemilihan 1 atau lebih paket sekaligus (penjumlahan otomatis)
     * serta penyimpanan foto bukti transfer langsung.
     */
    public Order createMultiPackageOrder(Student student, List<String> selectedPackages, int proofPageCount,
                                         String oneOnOneMode, String promoCode, String paymentMethod,
                                         String proofImagePath, String notes,
                                         String teamName, String memberNamesCsv)
            throws ValidationException, DatabaseException {

        if (selectedPackages == null || selectedPackages.isEmpty()) {
            throw new ValidationException("Pilih minimal 1 paket layanan sebelum checkout.");
        }
        String cleanMethod = ValidationUtil.requireNonBlank(paymentMethod, "Metode pembayaran");
        String cleanImage = ValidationUtil.requireNonBlank(proofImagePath, "Foto bukti transfer");

        String orderId = ValidationUtil.generateId("ORD");
        List<OrderItem> items = new ArrayList<>();
        double grandTotal = 0.0;
        String cleanMode = "TIM".equalsIgnoreCase(oneOnOneMode) ? "TIM" : "INDIVIDU";
        boolean hasOneOnOneTeam = false;
        int recordedPages = 0;

        for (String rawPkg : selectedPackages) {
            String code = rawPkg.trim().toUpperCase();
            if ("PROOFREADING".equals(code)) {
                if (proofPageCount <= 0) {
                    throw new ValidationException("Jumlah halaman Proofreading minimal 1 halaman.");
                }
                ProofreadingPackage pkg = new ProofreadingPackage();
                double sub = pkg.calculatePrice(proofPageCount);
                recordedPages = proofPageCount;
                items.add(new OrderItem(
                        ValidationUtil.generateId("ITM"), orderId, "PROOFREADING",
                        "01. Proofreading (" + proofPageCount + " halaman, 1x Revisi)",
                        "INDIVIDU", proofPageCount, sub));
                grandTotal += sub;
            } else if ("REGULER_BATCH".equals(code)) {
                RegularBatchPackage pkg = new RegularBatchPackage();
                double sub = pkg.calculatePrice(1);
                items.add(new OrderItem(
                        ValidationUtil.generateId("ITM"), orderId, "REGULER_BATCH",
                        "02. Kelas Reguler (Mentoring / Batch)",
                        "INDIVIDU", 0, sub));
                grandTotal += sub;
            } else if ("ONE_ON_ONE".equals(code)) {
                OneOnOnePackage pkg = new OneOnOnePackage(cleanMode);
                double sub = pkg.calculatePrice(cleanMode);
                if ("TIM".equals(cleanMode)) {
                    hasOneOnOneTeam = true;
                }
                items.add(new OrderItem(
                        ValidationUtil.generateId("ITM"), orderId, "ONE_ON_ONE",
                        "03. Kelas One on One (" + cleanMode + ")",
                        cleanMode, 0, sub));
                grandTotal += sub;
            }
        }

        if (items.isEmpty()) {
            throw new ValidationException("Pilihan paket tidak valid.");
        }

        // Terapkan kode promo pada total penjumlahan paket
        if (promoCode != null && promoCode.trim().equalsIgnoreCase("PEJUANG10")) {
            grandTotal = Math.round(grandTotal * 0.90);
        } else if (promoCode != null && promoCode.trim().equalsIgnoreCase("GAGASIN5K")) {
            grandTotal = Math.max(0.0, grandTotal - 5000.0);
        }

        EssayTeam team = null;
        if (hasOneOnOneTeam) {
            String cleanTeamName = ValidationUtil.requireNonBlank(teamName, "Nama tim untuk One on One Tim");
            team = new EssayTeam(ValidationUtil.generateId("TEAM"), cleanTeamName, student.getUserId());
            team.addMember(student);
            if (memberNamesCsv != null && !memberNamesCsv.trim().isEmpty()) {
                for (String memberName : memberNamesCsv.split(",")) {
                    if (!memberName.trim().isEmpty()) {
                        team.addMember(memberName.trim(), student.getInstitution());
                    }
                }
            }
        }

        String mainCode = items.size() > 1 ? "MULTI_PAKET" : items.get(0).getPackageCode();
        Order order = new Order(orderId, student.getUserId(), mainCode,
                hasOneOnOneTeam ? "TIM" : "INDIVIDU", recordedPages, promoCode, grandTotal, notes);
        for (OrderItem item : items) {
            order.addItem(item);
        }

        Payment payment = new Payment(
                ValidationUtil.generateId("PAY"),
                orderId,
                grandTotal,
                cleanMethod,
                cleanImage,
                cleanImage,
                "PENDING",
                null,
                null
        );

        orderDAO.saveWithTeamAndPayment(order, team, payment);
        return order;
    }

    /**
     * Synchronized: saat Admin memvalidasi foto pembayaran, hak LMS peserta terbuka penuh,
     * program mentoring terbentuk, dan Room Chat dengan Mentor otomatis dibuka!
     */
    // [PBO - SYNCHRONIZED]: Mengunci validasi pembayaran Admin agar tidak membuat MentorshipProgram/ChatRoom ganda jika diklik 2x bersamaan.
    public synchronized void verifyOrderPayment(String orderId, String adminId, String decision, String assignedMentorId)
            throws ValidationException, DatabaseException {
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order tidak ditemukan.");
        }

        if ("VERIFIED".equalsIgnoreCase(decision)) {
            orderDAO.updatePaymentVerification(orderId, "VERIFIED", "ACTIVE", adminId);

            String mentorId = (assignedMentorId != null && !assignedMentorId.trim().isEmpty())
                    ? assignedMentorId.trim() : "USR-MNT-01";
            User mentorUser = userDAO.findById(mentorId);
            String mentorName = (mentorUser != null) ? mentorUser.getFullName() : "Mentor Gagasin.Aja";

            boolean hasOneOnOne = order.containsPackage("ONE_ON_ONE");
            boolean hasReguler = order.containsPackage("REGULER_BATCH");
            boolean hasProof = order.containsPackage("PROOFREADING");

            if ((hasOneOnOne || hasReguler) && mentorshipDAO.findByOrderId(orderId) == null) {
                int maxSessions = hasOneOnOne ? 3 : 2;
                String progType = hasOneOnOne ? "ONE_ON_ONE" : "REGULER_BATCH";
                MentorshipProgram prog = new MentorshipProgram(
                        ValidationUtil.generateId("MNT"),
                        order.getOrderId(),
                        order.getStudentId(),
                        order.getStudentName(),
                        mentorId,
                        mentorName,
                        progType,
                        maxSessions,
                        "AKTIF"
                );
                mentorshipDAO.save(prog);

                if (hasOneOnOne) {
                    mentorshipDAO.insertMilestone(new TimelineMilestone(
                            ValidationUtil.generateId("MLS"), prog.getProgramId(),
                            "1. Bedah Tema Lomba & Brainstorming Gagasan", LocalDate.now().plusDays(3), false));
                    mentorshipDAO.insertMilestone(new TimelineMilestone(
                            ValidationUtil.generateId("MLS"), prog.getProgramId(),
                            "2. Penyusunan Outline & Penulisan Draf Lengkap", LocalDate.now().plusDays(10), false));
                    mentorshipDAO.insertMilestone(new TimelineMilestone(
                            ValidationUtil.generateId("MLS"), prog.getProgramId(),
                            "3. Proofreading & Finalisasi Sebelum Submission", LocalDate.now().plusDays(17), false));
                } else {
                    mentorshipDAO.insertMilestone(new TimelineMilestone(
                            ValidationUtil.generateId("MLS"), prog.getProgramId(),
                            "1. Pelajari Modul Strategi Juara & Kumpulkan Tugas Praktik", LocalDate.now().plusDays(5), false));
                }
            }

            // Buka akses Room Chat LMS sesuai paket
            if (hasReguler) {
                chatDAO.addMember("CRM-BATCH-01", order.getStudentId());
            }
            chatDAO.addMember("CRM-PEJUANG-01", order.getStudentId());

            if (hasOneOnOne || hasProof) {
                ChatRoom existingDirect = chatDAO.findDirectRoom(order.getStudentId(), mentorId);
                if (existingDirect == null) {
                    String roomId = ValidationUtil.generateId("CRM");
                    String roomLabel = "Pendampingan " + order.getStudentName() + " & " + mentorName;
                    ChatRoom direct = new ChatRoom(
                            roomId,
                            roomLabel,
                            "MENTOR_DIRECT",
                            hasOneOnOne ? "ONE_ON_ONE" : "PROOFREADING",
                            order.getStudentId(),
                            mentorId,
                            "Ruang konsultasi privat bersama Mentor pendamping di dalam Gagasin LMS."
                    );
                    chatDAO.save(direct);
                    chatDAO.addMember(roomId, order.getStudentId());
                    chatDAO.addMember(roomId, mentorId);
                    chatDAO.insertMessage(new ChatMessage(
                            ValidationUtil.generateId("MSG"),
                            roomId,
                            mentorId,
                            mentorName,
                            "MENTOR",
                            "Halo " + order.getStudentName() + "! Pembayaranmu sudah tervalidasi Admin. Selamat datang di Gagasin LMS—silakan ceritakan target lomba atau draf esaimu di room chat ini ya!",
                            null
                    ));
                }
            }
        } else {
            orderDAO.updatePaymentVerification(orderId, "REJECTED", "CANCELLED", adminId);
        }
    }

    public void updateOrderNotesAndPhoto(String orderId, String studentId, String notes, String method, String newImageFile)
            throws ValidationException, UnauthorizedException, DatabaseException {
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order tidak ditemukan.");
        }
        if (!order.getStudentId().equals(studentId)) {
            throw new UnauthorizedException("Anda tidak berhak mengubah pesanan milik pengguna lain.");
        }
        order.setNotes(notes == null ? "" : notes.trim());
        orderDAO.update(order);
        if (newImageFile != null && !newImageFile.trim().isEmpty()) {
            orderDAO.updatePaymentProof(orderId, method, newImageFile.trim());
        }
    }

    public void deleteOrder(String orderId, String requesterId, String role)
            throws ValidationException, UnauthorizedException, DatabaseException {
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order tidak ditemukan.");
        }
        if (!"ADMIN".equalsIgnoreCase(role)) {
            if (!order.getStudentId().equals(requesterId)) {
                throw new UnauthorizedException("Tidak memiliki izin menghapus order ini.");
            }
            if (!order.canBeCancelled()) {
                throw new ValidationException("Hanya pesanan berstatus PENDING yang dapat dibatalkan.");
            }
        }
        orderDAO.deleteById(orderId);
    }

    public boolean hasVerifiedLmsAccess(User user) throws DatabaseException {
        if (user == null) return false;
        if ("ADMIN".equalsIgnoreCase(user.getRoleName()) || "MENTOR".equalsIgnoreCase(user.getRoleName())) {
            return true;
        }
        return !orderDAO.findActivePackagesByStudent(user.getUserId()).isEmpty();
    }

    public List<Order> findAllOrders() throws DatabaseException {
        return orderDAO.findAll();
    }

    public List<Order> findOrdersByStudent(String studentId) throws DatabaseException {
        return orderDAO.findByStudentId(studentId);
    }

    public List<String> findActivePackages(String studentId) throws DatabaseException {
        return orderDAO.findActivePackagesByStudent(studentId);
    }

    public List<EssayTeam> findTeamsByLeader(String leaderId) throws DatabaseException {
        return orderDAO.findTeamsByLeader(leaderId);
    }

    public void deleteTeam(String teamId) throws DatabaseException {
        orderDAO.deleteTeamById(teamId);
    }
}

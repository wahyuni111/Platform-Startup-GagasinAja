package com.gagasinaja.service;

import com.gagasinaja.dao.PackageOrderDAO;
import com.gagasinaja.dao.ResourceDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.EssayModule;
import com.gagasinaja.model.EssayTemplate;
import com.gagasinaja.model.LearningResource;
import com.gagasinaja.model.User;
import com.gagasinaja.util.ValidationUtil;
import java.util.List;

/**
 * Service Pusat Sumber Belajar (Modul & Template) dengan validasi hak akses berbasis paket.
 */
// [PBO - POLYMORPHISM (LearningResource) & CRUD]: Membuat/mengubah EssayModule atau EssayTemplate lewat referensi induk LearningResource.
public class ResourceService {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final PackageOrderDAO orderDAO = new PackageOrderDAO();

    public List<LearningResource> getAllResources() throws DatabaseException {
        return resourceDAO.findAll();
    }

    // [PBO - POLYMORPHISM & PAYMENT GATE]: Cek hak akses paket memakai method polimorfik getRoleName().
    public boolean canUserAccess(User user, LearningResource resource) throws DatabaseException {
        if (!resource.isPremiumOnly()) {
            return true;
        }
        if ("ADMIN".equalsIgnoreCase(user.getRoleName()) || "MENTOR".equalsIgnoreCase(user.getRoleName())) {
            return true;
        }
        List<String> activePackages = orderDAO.findActivePackagesByStudent(user.getUserId());
        return activePackages.contains("REGULER_BATCH") || activePackages.contains("ONE_ON_ONE");
    }

    public void createResource(String type, String title, String category, String description, String fileUrl,
                               boolean premiumOnly, int moduleOrder, int durationMinutes,
                               String formatType, String essayStyle, String creatorId)
            throws ValidationException, DatabaseException {
        String id = ValidationUtil.generateId("RES");
        String cleanTitle = ValidationUtil.requireNonBlank(title, "Judul materi/template");
        String cleanCat = ValidationUtil.requireNonBlank(category, "Kategori");
        String cleanUrl = ValidationUtil.requireNonBlank(fileUrl, "Tautan berkas");
        String cleanDesc = description == null ? "" : description.trim();

        LearningResource resource;
        if ("TEMPLATE".equalsIgnoreCase(type)) {
            resource = new EssayTemplate(id, cleanTitle, cleanCat, cleanDesc, cleanUrl, premiumOnly,
                    creatorId, formatType, essayStyle);
        } else {
            resource = new EssayModule(id, cleanTitle, cleanCat, cleanDesc, cleanUrl, premiumOnly,
                    creatorId, Math.max(1, moduleOrder), Math.max(10, durationMinutes));
        }
        resourceDAO.save(resource);
    }

    public void updateResource(String resourceId, String title, String category, String description,
                               String fileUrl, boolean premiumOnly)
            throws ValidationException, DatabaseException {
        LearningResource existing = resourceDAO.findById(resourceId);
        if (existing == null) {
            throw new ValidationException("Materi/template tidak ditemukan.");
        }
        existing.setTitle(ValidationUtil.requireNonBlank(title, "Judul"));
        existing.setCategory(ValidationUtil.requireNonBlank(category, "Kategori"));
        existing.setDescription(description == null ? "" : description.trim());
        existing.setFileUrl(ValidationUtil.requireNonBlank(fileUrl, "Tautan berkas"));
        existing.setPremiumOnly(premiumOnly);
        resourceDAO.update(existing);
    }

    public void deleteResource(String resourceId) throws DatabaseException {
        resourceDAO.deleteById(resourceId);
    }
}

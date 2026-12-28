document.addEventListener("DOMContentLoaded", () => {
    // 1. Public Dynamic Island Navbar (Scroll morph + Mobile expand/Escape)
    const islandHeader = document.getElementById("islandHeader");
    const islandShell = document.getElementById("islandShell");
    const mobileMenuBtn = document.getElementById("mobileNavToggle");
    const mobileMenuPanel = document.getElementById("mobileNavDrawer");

    if (islandHeader) {
        function syncIslandScroll() {
            islandHeader.classList.toggle("is-scrolled", window.scrollY > 44);
        }
        syncIslandScroll();
        window.addEventListener("scroll", syncIslandScroll, { passive: true });
    }

    if (mobileMenuBtn && islandShell) {
        function setIslandMenu(open) {
            islandShell.classList.toggle("island-open", open);
            mobileMenuBtn.setAttribute("aria-expanded", open ? "true" : "false");
            if (!open) mobileMenuBtn.focus();
        }
        mobileMenuBtn.addEventListener("click", () => {
            setIslandMenu(!islandShell.classList.contains("island-open"));
        });
        if (mobileMenuPanel) {
            mobileMenuPanel.querySelectorAll("a[href^='#'], a[href*='#']").forEach((lnk) => {
                lnk.addEventListener("click", () => setIslandMenu(false));
            });
        }
        document.addEventListener("keydown", (e) => {
            if (e.key === "Escape" && islandShell.classList.contains("island-open")) {
                setIslandMenu(false);
            }
        });
        document.addEventListener("click", (e) => {
            if (islandShell.classList.contains("island-open") && !islandShell.contains(e.target)) {
                islandShell.classList.remove("island-open");
                mobileMenuBtn.setAttribute("aria-expanded", "false");
            }
        });
    }

    // 1b. Authenticated LMS Sidebar (Desktop Collapse + Mobile Slide-over Sheet)
    const appShell = document.getElementById("appShell");
    const appSidebar = document.getElementById("appSidebar");
    const collapseBtn = document.getElementById("sidebarCollapseBtn");
    const mobileSidebarBtn = document.getElementById("sidebarMobileTrigger");
    const mobileSidebarClose = document.getElementById("sidebarMobileClose");
    const sidebarBackdrop = document.getElementById("sidebarBackdrop");

    if (appShell && collapseBtn) {
        try {
            if (localStorage.getItem("gagasin_sidebar_collapsed") === "1") {
                appShell.classList.add("sidebar-collapsed");
                collapseBtn.setAttribute("aria-expanded", "false");
            }
        } catch (ignored) {}

        collapseBtn.addEventListener("click", () => {
            const collapsed = appShell.classList.toggle("sidebar-collapsed");
            collapseBtn.setAttribute("aria-expanded", collapsed ? "false" : "true");
            try {
                localStorage.setItem("gagasin_sidebar_collapsed", collapsed ? "1" : "0");
            } catch (ignored) {}
        });
    }

    if (appSidebar && mobileSidebarBtn) {
        function setMobileSidebar(open) {
            appSidebar.classList.toggle("mobile-open", open);
            if (sidebarBackdrop) sidebarBackdrop.classList.toggle("open", open);
            mobileSidebarBtn.setAttribute("aria-expanded", open ? "true" : "false");
            if (open) {
                const firstLink = appSidebar.querySelector("a, button");
                if (firstLink) firstLink.focus();
            } else {
                mobileSidebarBtn.focus();
            }
        }

        mobileSidebarBtn.addEventListener("click", () => {
            setMobileSidebar(!appSidebar.classList.contains("mobile-open"));
        });
        if (mobileSidebarClose) {
            mobileSidebarClose.addEventListener("click", () => setMobileSidebar(false));
        }
        if (sidebarBackdrop) {
            sidebarBackdrop.addEventListener("click", () => setMobileSidebar(false));
        }
        document.addEventListener("keydown", (e) => {
            if (e.key === "Escape" && appSidebar.classList.contains("mobile-open")) {
                setMobileSidebar(false);
            }
        });
    }

    // 2. Kalkulator Harga Proofreading + Multi-Paket Penjumlahan (Landing & Orders)
    function calcProofreading(pages) {
        const p = Math.max(1, parseInt(pages || "1", 10));
        if (p <= 7) return { total: 20000, tierIdx: 0, label: "Maksimal 7 halaman" };
        if (p <= 12) return { total: 35000, tierIdx: 1, label: "8 sampai 12 halaman" };
        if (p <= 15) return { total: 40000, tierIdx: 2, label: "13 sampai 15 halaman" };
        const extra = p - 15;
        return {
            total: 40000 + extra * 1000,
            tierIdx: 3,
            label: "16+ halaman (Rp40.000 + " + extra + " x Rp1.000)"
        };
    }

    const proofSlider = document.getElementById("proofPageRange");
    const proofInput = document.getElementById("proofPageInput");
    const proofPriceEl = document.getElementById("proofPriceResult");
    const proofTierNote = document.getElementById("proofTierNote");
    const oneOnOnePriceEl = document.getElementById("oneOnOnePrice");
    const modeButtons = document.querySelectorAll("[data-oneonone-mode]");
    const promoInput = document.getElementById("multiPromoInput");

    let currentOneOnOneMode = document.getElementById("hiddenOneOnOneMode")
        ? document.getElementById("hiddenOneOnOneMode").value
        : "INDIVIDU";

    function updateMultiPackageSummary() {
        const pages = proofInput ? Math.max(1, parseInt(proofInput.value || "7", 10)) : 7;
        const proofData = calcProofreading(pages);

        if (proofSlider) proofSlider.value = Math.min(40, pages);
        if (proofPriceEl) proofPriceEl.textContent = "Rp" + proofData.total.toLocaleString("id-ID");
        if (proofTierNote) proofTierNote.textContent = proofData.label + " (1x Revisi)";

        document.querySelectorAll(".tier-row").forEach((r, idx) => {
            r.classList.toggle("active-tier", idx === proofData.tierIdx);
        });

        const pkgCheckboxes = document.querySelectorAll("input[name='selectedPackages']");
        let totalSum = 0;
        const selectedList = [];
        const chosenLabels = [];

        pkgCheckboxes.forEach((cb) => {
            const card = cb.closest(".pkg-poster-card, .checkout-pkg-option");
            if (card) card.classList.toggle("selected", cb.checked);

            if (cb.checked) {
                selectedList.push(cb.value);
                if (cb.value === "PROOFREADING") {
                    totalSum += proofData.total;
                    chosenLabels.push("Proofreading (" + pages + " hal)");
                } else if (cb.value === "REGULER_BATCH") {
                    totalSum += 20000;
                    chosenLabels.push("Kelas Reguler");
                } else if (cb.value === "ONE_ON_ONE") {
                    const p = currentOneOnOneMode === "TIM" ? 80000 : 65000;
                    totalSum += p;
                    chosenLabels.push("One on One " + currentOneOnOneMode);
                }
            }
        });

        const promoVal = promoInput ? promoInput.value.trim().toUpperCase() : "";
        if (totalSum > 0) {
            if (promoVal === "PEJUANG10") totalSum = Math.round(totalSum * 0.9);
            else if (promoVal === "GAGASIN5K") totalSum = Math.max(0, totalSum - 5000);
        }

        const totalEl = document.getElementById("multiTotalDisplay");
        const listEl = document.getElementById("multiSelectedSummary");
        const proceedBtn = document.getElementById("landingProceedBtn");
        const teamWrap = document.getElementById("checkoutTeamWrap");
        const pageWrap = document.getElementById("checkoutPageWrap");

        if (totalEl) {
            totalEl.textContent = "Rp" + totalSum.toLocaleString("id-ID");
        }
        if (listEl) {
            listEl.textContent = chosenLabels.length > 0
                ? chosenLabels.join(" + ")
                : "Belum ada paket dipilih. Centang minimal 1 paket di atas.";
        }
        if (proceedBtn) {
            const base = proceedBtn.getAttribute("data-base-href") || "orders";
            const pkgsParam = selectedList.length > 0 ? selectedList.join(",") : "REGULER_BATCH";
            proceedBtn.href = base + "?pkgs=" + encodeURIComponent(pkgsParam)
                + "&pages=" + pages + "&mode=" + currentOneOnOneMode
                + "&promo=" + encodeURIComponent(promoVal);
        }
        if (teamWrap) {
            const isOneOnOneChecked = selectedList.includes("ONE_ON_ONE");
            teamWrap.style.display = (isOneOnOneChecked && currentOneOnOneMode === "TIM") ? "block" : "none";
        }
        if (pageWrap) {
            pageWrap.style.display = selectedList.includes("PROOFREADING") ? "block" : "none";
        }
    }

    if (proofSlider) {
        proofSlider.addEventListener("input", (e) => {
            if (proofInput) proofInput.value = e.target.value;
            updateMultiPackageSummary();
        });
    }
    if (proofInput) {
        proofInput.addEventListener("input", updateMultiPackageSummary);
    }
    if (promoInput) {
        promoInput.addEventListener("input", updateMultiPackageSummary);
    }

    document.querySelectorAll("input[name='selectedPackages']").forEach((cb) => {
        cb.addEventListener("change", updateMultiPackageSummary);
    });

    modeButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            modeButtons.forEach((b) => {
                b.classList.remove("btn-primary", "btn-teal");
                b.classList.add("btn-outline");
                b.setAttribute("aria-pressed", "false");
            });
            const mode = btn.getAttribute("data-oneonone-mode");
            currentOneOnOneMode = mode;
            const hiddenMode = document.getElementById("hiddenOneOnOneMode");
            if (hiddenMode) hiddenMode.value = mode;

            btn.classList.remove("btn-outline");
            btn.classList.add(mode === "TIM" ? "btn-teal" : "btn-primary");
            btn.setAttribute("aria-pressed", "true");
            if (oneOnOnePriceEl) {
                oneOnOnePriceEl.textContent = mode === "TIM" ? "Rp80.000" : "Rp65.000";
            }
            updateMultiPackageSummary();
        });
    });

    updateMultiPackageSummary();

    // 3. Preview Foto Bukti Transfer sebelum Upload
    const photoInput = document.getElementById("proofPhotoInput");
    const photoPreview = document.getElementById("proofPhotoPreview");
    const photoFileName = document.getElementById("proofPhotoName");
    if (photoInput) {
        photoInput.addEventListener("change", () => {
            const file = photoInput.files && photoInput.files[0];
            if (file) {
                if (photoFileName) photoFileName.textContent = "Terpilih: " + file.name;
                if (photoPreview) {
                    const reader = new FileReader();
                    reader.onload = (ev) => {
                        photoPreview.src = ev.target.result;
                        photoPreview.style.display = "block";
                    };
                    reader.readAsDataURL(file);
                }
            }
        });
    }

    // 4. Auto-scroll Chat Room ke Pesan Paling Bawah + Polling Ringan
    const chatBox = document.getElementById("chatMessagesBox");
    if (chatBox) {
        chatBox.scrollTop = chatBox.scrollHeight;
        const pollUrl = chatBox.getAttribute("data-poll-url");
        if (pollUrl) {
            setInterval(async () => {
                try {
                    const resp = await fetch(pollUrl);
                    if (!resp.ok) return;
                    const msgs = await resp.json();
                    const prevCount = parseInt(chatBox.getAttribute("data-msg-count") || "0", 10);
                    if (msgs.length !== prevCount) {
                        location.reload();
                    }
                } catch (ignored) {}
            }, 5000);
        }
    }

    // 5. Accessible Modal Escape + Backdrop Close
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") {
            const openModalEl = document.querySelector(".modal-backdrop.open");
            if (openModalEl) {
                closeModal(openModalEl.id);
            }
        }
    });

    document.querySelectorAll(".modal-backdrop").forEach((backdrop) => {
        backdrop.addEventListener("click", (e) => {
            if (e.target === backdrop) {
                closeModal(backdrop.id);
            }
        });
    });

    // 6. Toggle Tampilkan / Sembunyikan Password pada Halaman Autentikasi
    document.querySelectorAll("[data-password-toggle]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-password-toggle");
            const input = targetId ? document.getElementById(targetId) : null;
            if (!input) return;
            const reveal = input.type === "password";
            input.type = reveal ? "text" : "password";
            btn.setAttribute("aria-pressed", reveal ? "true" : "false");
            btn.setAttribute("aria-label", reveal ? "Sembunyikan password" : "Tampilkan password");
        });
    });

    // 7. Auto-tutup flash alert
    setTimeout(() => {
        document.querySelectorAll(".alert[data-autoclose='true']").forEach((a) => {
            a.style.opacity = "0";
            setTimeout(() => a.remove(), 250);
        });
    }, 6500);
});

let lastModalTrigger = null;

function fillDemoAccount(email, pass) {
    const emailEl = document.getElementById("loginEmail");
    const passEl = document.getElementById("loginPassword");
    if (emailEl && passEl) {
        emailEl.value = email;
        passEl.value = pass;
        emailEl.focus();
    }
}

function openModal(id) {
    const el = document.getElementById(id);
    if (!el) return;
    lastModalTrigger = document.activeElement;
    el.classList.add("open");
    el.setAttribute("aria-hidden", "false");
    const firstFocusable = el.querySelector("button, [href], input:not([type='hidden']), select, textarea");
    if (firstFocusable) firstFocusable.focus();
}

function closeModal(id) {
    const el = document.getElementById(id);
    if (!el) return;
    el.classList.remove("open");
    el.setAttribute("aria-hidden", "true");
    if (lastModalTrigger && typeof lastModalTrigger.focus === "function") {
        lastModalTrigger.focus();
        lastModalTrigger = null;
    }
}

function openPhotoZoom(srcUrl) {
    const img = document.getElementById("zoomModalImg");
    if (img) img.src = srcUrl;
    openModal("modalZoomPhoto");
}
